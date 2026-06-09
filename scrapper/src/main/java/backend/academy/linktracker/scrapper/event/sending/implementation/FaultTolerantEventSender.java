package backend.academy.linktracker.scrapper.event.sending.implementation;

import backend.academy.linktracker.grpc.bot.BatchLinkUpdate;
import backend.academy.linktracker.grpc.bot.FailLinkUpdate;
import backend.academy.linktracker.grpc.bot.LinkUpdate;
import backend.academy.linktracker.scrapper.clients.dto.LastUpdate;
import backend.academy.linktracker.scrapper.domain.jpa.entity.NotificationEventEntity;
import backend.academy.linktracker.scrapper.dto.GeneralLastUpdate;
import backend.academy.linktracker.scrapper.event.sending.EventSender;
import backend.academy.linktracker.scrapper.event.sending.exception.UnRetryableException;
import backend.academy.linktracker.scrapper.services.converter.ConverterToByte;
import com.google.protobuf.InvalidProtocolBufferException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import java.net.URI;
import java.time.OffsetDateTime;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class FaultTolerantEventSender implements EventSender {
    private final EventSender grpcEventSender;
    private final ConverterToByte avroConverter;
    private final EventSender kafkaEventSender;
    private static final String FAIL_PROCESS_LINK_MESSAGE_TYPE = "FAIL";
    private static final String SUCCESS_PROCESS_LINK_MESSAGE_TYPE = "SUCCESS";

    public FaultTolerantEventSender(
            @Qualifier("grpcEventSender") EventSender grpcEventSender,
            @Qualifier("avroConverter") ConverterToByte avroConverter,
            @Qualifier("kafkaEventSender") EventSender kafkaEventSender) {
        this.grpcEventSender = grpcEventSender;
        this.avroConverter = avroConverter;
        this.kafkaEventSender = kafkaEventSender;
    }

    @Override
    @CircuitBreaker(name = "SenderToBotCircuitBreaker", fallbackMethod = "faultTolerantSend")
    public void send(NotificationEventEntity notificationEventEntity) {
        byte[] protoPayload = notificationEventEntity.getPayload();
        byte[] avroPayload = getAvroPayload(notificationEventEntity);
        notificationEventEntity.setPayload(avroPayload);

        try {
            kafkaEventSender.send(notificationEventEntity);
        } catch (Exception e) {
            notificationEventEntity.setPayload(protoPayload);
            throw e;
        }
    }

    public void faultTolerantSend(NotificationEventEntity notificationEventEntity, Exception e) {
        log.atError()
                .addKeyValue("event", "fail to send message by kafka")
                .setCause(e)
                .log();
        grpcEventSender.send(notificationEventEntity);
    }

    public void faultTolerantSend(NotificationEventEntity notificationEventEntity, UnRetryableException e) {
        log.atError()
                .addKeyValue("event", "fail to send message by kafka")
                .setCause(e)
                .log();
        throw e;
    }

    private byte[] getAvroPayload(NotificationEventEntity notificationEventEntity) {
        byte[] protoPayload = notificationEventEntity.getPayload();
        try {
            return switch (notificationEventEntity.getMessageType()) {
                case SUCCESS_PROCESS_LINK_MESSAGE_TYPE -> {
                    BatchLinkUpdate batchLinkUpdateProto = BatchLinkUpdate.parseFrom(protoPayload);

                    yield avroConverter.getByteOfSuccessMessage(
                            batchLinkUpdateProto.getId(),
                            URI.create(batchLinkUpdateProto.getUrl()),
                            batchLinkUpdateProto.getTgChatIdsList(),
                            getLastUpdate(batchLinkUpdateProto.getUpdatesList()));
                }
                case FAIL_PROCESS_LINK_MESSAGE_TYPE -> {
                    FailLinkUpdate failLinkUpdateProto = FailLinkUpdate.parseFrom(protoPayload);

                    yield avroConverter.getByteOfFailMessage(
                            failLinkUpdateProto.getId(),
                            URI.create(failLinkUpdateProto.getUrl()),
                            failLinkUpdateProto.getTgChatIdsList());
                }
                default -> throw new UnRetryableException("fail to find suitable message type");
            };
        } catch (InvalidProtocolBufferException e) {
            throw new UnRetryableException("fail to parse payload", e);
        }
    }

    private List<? extends LastUpdate> getLastUpdate(List<LinkUpdate> linkUpdateProto) {
        return linkUpdateProto.stream()
                .map(update -> new GeneralLastUpdate(
                        update.getTitle(),
                        update.getDescriptionPreview(),
                        OffsetDateTime.parse(update.getTimeOfCreating()),
                        update.getTypeOfEvent(),
                        update.getUserName()))
                .toList();
    }
}
