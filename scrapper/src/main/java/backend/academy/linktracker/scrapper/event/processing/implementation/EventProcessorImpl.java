package backend.academy.linktracker.scrapper.event.processing.implementation;

import backend.academy.linktracker.scrapper.domain.jpa.entity.NotificationEventEntity;
import backend.academy.linktracker.scrapper.domain.repositories.NotificationEventRepository;
import backend.academy.linktracker.scrapper.event.processing.EventProcessor;
import backend.academy.linktracker.scrapper.event.processing.properties.ProcessingProperties;
import backend.academy.linktracker.scrapper.event.sending.EventSender;
import backend.academy.linktracker.scrapper.event.sending.exception.RetryableException;
import backend.academy.linktracker.scrapper.event.sending.exception.UnRetryableException;
import backend.academy.linktracker.scrapper.properties.NotificationEventProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.OffsetDateTime;

@RequiredArgsConstructor
@Component
public class EventProcessorImpl implements EventProcessor {
    private final NotificationEventRepository notificationEventRepository;
    private final ProcessingProperties processingProperties;
    private final EventSender eventSender;
    private final NotificationEventProperties notificationEventProperties;
    private static final int ONE_MORE_VALUE_PER_ATTEMPTS = 1;

    @Transactional
    public void sendEvent(NotificationEventEntity notificationEvent) {
        if(notificationEvent.getAttemptCount() < processingProperties.getMaxAttempts()) {
            notificationEventRepository.deleteEvents(notificationEvent.getId());
        } else {
            try {
                eventSender.send(notificationEvent);
            } catch (UnRetryableException e) {
                notificationEventRepository.changeStatusOfEvents(notificationEvent.getId(), notificationEventProperties.getErrorStatus());
            } catch (RetryableException e) {
                var nextAttemptAt = OffsetDateTime.now()
                    .plusSeconds((long) notificationEvent.getAttemptCount() * processingProperties.getRetrySecond());

                notificationEventRepository.changeEvent(notificationEvent.getId(), nextAttemptAt, notificationEvent.getAttemptCount() + ONE_MORE_VALUE_PER_ATTEMPTS);
            }
        }
    }
}
