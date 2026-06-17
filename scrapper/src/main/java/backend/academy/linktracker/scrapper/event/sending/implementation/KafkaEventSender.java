package backend.academy.linktracker.scrapper.event.sending.implementation;

import backend.academy.linktracker.scrapper.domain.jpa.entity.NotificationEventEntity;
import backend.academy.linktracker.scrapper.event.sending.EventSender;
import backend.academy.linktracker.scrapper.event.sending.exception.RetryableException;
import backend.academy.linktracker.scrapper.event.sending.exception.UnRetryableException;
import backend.academy.linktracker.scrapper.event.sending.properties.SenderProperties;
import backend.academy.linktracker.scrapper.properties.KafkaTopicProperties;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.KafkaException;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class KafkaEventSender implements EventSender {
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final KafkaTopicProperties kafkaTopicProperties;
    private final SenderProperties senderProperties;
    private static final String FAIL_TO_PROCESS_EVENT = "fail to process event";
    private static final String FAIL_TO_SEND_EVENT = "fail to send event";

    @Override
    public void send(NotificationEventEntity notificationEventEntity) {
        try {
            kafkaTemplate
                    .send(
                            kafkaTopicProperties.getTopicName(),
                            notificationEventEntity.getLink(),
                            notificationEventEntity.getPayload())
                    .get(senderProperties.getKafkaTimeout(), TimeUnit.MILLISECONDS);

        } catch (ExecutionException | TimeoutException | KafkaException e) {
            throw new RetryableException(FAIL_TO_SEND_EVENT, e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RetryableException(FAIL_TO_SEND_EVENT, e);
        } catch (Exception e) {
            throw new UnRetryableException(FAIL_TO_PROCESS_EVENT, e);
        }
    }
}
