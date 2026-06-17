package backend.academy.linktracker.scrapper.event.processing.implementation;

import backend.academy.linktracker.scrapper.domain.jpa.entity.NotificationEventEntity;
import backend.academy.linktracker.scrapper.domain.repositories.NotificationEventRepository;
import backend.academy.linktracker.scrapper.event.processing.EventProcessor;
import backend.academy.linktracker.scrapper.event.processing.properties.ProcessingProperties;
import backend.academy.linktracker.scrapper.event.sending.EventSender;
import backend.academy.linktracker.scrapper.event.sending.exception.RetryableException;
import backend.academy.linktracker.scrapper.event.sending.exception.UnRetryableException;
import backend.academy.linktracker.scrapper.properties.NotificationEventProperties;
import java.time.OffsetDateTime;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EventProcessorImpl implements EventProcessor {
    private final NotificationEventRepository notificationEventRepository;
    private final ProcessingProperties processingProperties;
    private final EventSender eventSender;
    private final NotificationEventProperties notificationEventProperties;
    private static final int ONE_MORE_VALUE_PER_ATTEMPTS = 1;

    public EventProcessorImpl(
            NotificationEventRepository notificationEventRepository,
            ProcessingProperties processingProperties,
            @Qualifier("faultTolerantEventSender") EventSender eventSender,
            NotificationEventProperties notificationEventProperties) {
        this.notificationEventRepository = notificationEventRepository;
        this.processingProperties = processingProperties;
        this.eventSender = eventSender;
        this.notificationEventProperties = notificationEventProperties;
    }

    @Transactional
    @Override
    public void sendEvent(NotificationEventEntity notificationEvent) {
        if (notificationEvent.getAttemptCount() > processingProperties.getMaxAttempts()) {
            notificationEventRepository.deleteEvents(notificationEvent.getId());
        } else {
            try {
                eventSender.send(notificationEvent);
                notificationEventRepository.deleteEvents(notificationEvent.getId());
            } catch (UnRetryableException e) {
                notificationEventRepository.changeStatusOfEvents(
                        notificationEvent.getId(), notificationEventProperties.getErrorStatus());
            } catch (RetryableException e) {
                var nextAttemptAt = OffsetDateTime.now()
                        .plusSeconds(
                                (long) notificationEvent.getAttemptCount() * processingProperties.getRetrySecond());

                notificationEventRepository.changeEvent(
                        notificationEvent.getId(),
                        nextAttemptAt,
                        notificationEvent.getAttemptCount() + ONE_MORE_VALUE_PER_ATTEMPTS);
            }
        }
    }
}
