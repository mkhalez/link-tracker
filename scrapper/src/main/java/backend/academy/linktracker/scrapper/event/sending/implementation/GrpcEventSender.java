package backend.academy.linktracker.scrapper.event.sending.implementation;

import backend.academy.linktracker.grpc.bot.BatchLinkUpdate;
import backend.academy.linktracker.grpc.bot.BotServiceGrpc;
import backend.academy.linktracker.grpc.bot.FailLinkUpdate;
import backend.academy.linktracker.scrapper.domain.jpa.entity.NotificationEventEntity;
import backend.academy.linktracker.scrapper.event.sending.EventSender;
import backend.academy.linktracker.scrapper.event.sending.exception.RetryableException;
import backend.academy.linktracker.scrapper.event.sending.exception.UnRetryableException;
import backend.academy.linktracker.scrapper.event.sending.properties.SenderProperties;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class GrpcEventSender implements EventSender {
    private final BotServiceGrpc.BotServiceBlockingStub botServiceBlockingStub;
    private final SenderProperties properties;

    private static final String FAIL_PROCESS_LINK_MESSAGE_TYPE = "FAIL";
    private static final String SUCCESS_PROCESS_LINK_MESSAGE_TYPE = "SUCCESS";
    private static final String FAIL_TO_PROCESS_EVENT = "fail to process event";
    private static final String FAIL_TO_SEND_EVENT = "fail to send event";

    private static final Set<Status.Code> retryableStatuses = Set.of(
            Status.Code.UNAVAILABLE,
            Status.Code.DEADLINE_EXCEEDED,
            Status.Code.RESOURCE_EXHAUSTED,
            Status.Code.INTERNAL);

    @Override
    public void send(NotificationEventEntity notificationEventEntity) {
        var stub = botServiceBlockingStub.withDeadlineAfter(properties.getGrpcTimeout(), TimeUnit.MILLISECONDS);
        try {
            switch (notificationEventEntity.getMessageType()) {
                case SUCCESS_PROCESS_LINK_MESSAGE_TYPE:
                    stub.updateBot(BatchLinkUpdate.parseFrom(notificationEventEntity.getPayload()));
                    break;
                case FAIL_PROCESS_LINK_MESSAGE_TYPE:
                    stub.failUpdateLink(FailLinkUpdate.parseFrom(notificationEventEntity.getPayload()));
                    break;
                default:
                    throw new IllegalArgumentException("fail to find suitable message type");
            }
        } catch (StatusRuntimeException e) {
            if (retryableStatuses.contains(e.getStatus().getCode())) {
                throw new RetryableException(FAIL_TO_SEND_EVENT, e);
            }

            throw new UnRetryableException(FAIL_TO_PROCESS_EVENT, e);
        } catch (Exception e) {
            throw new UnRetryableException(FAIL_TO_PROCESS_EVENT, e);
        }
    }
}
