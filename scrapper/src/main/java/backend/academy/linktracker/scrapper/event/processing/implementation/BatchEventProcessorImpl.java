package backend.academy.linktracker.scrapper.event.processing.implementation;

import backend.academy.linktracker.scrapper.domain.jpa.entity.NotificationEventEntity;
import backend.academy.linktracker.scrapper.domain.repositories.NotificationEventRepository;
import backend.academy.linktracker.scrapper.event.processing.BatchEventProcessor;
import backend.academy.linktracker.scrapper.event.processing.EventProcessor;
import backend.academy.linktracker.scrapper.event.processing.properties.ProcessingProperties;
import backend.academy.linktracker.scrapper.properties.NotificationEventProperties;
import java.time.OffsetDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Service
public class BatchEventProcessorImpl implements BatchEventProcessor {
    private final EventProcessor eventProcessor;
    private final NotificationEventProperties notificationEventProperties;
    private final NotificationEventRepository notificationEventRepository;
    private final ProcessingProperties processingProperties;

    @Transactional
    @Override
    public boolean processNextBatch() {
        List<NotificationEventEntity> notificationEvents = notificationEventRepository.getEvents(
                processingProperties.getEventLimit(),
                OffsetDateTime.now(),
                notificationEventProperties.getPendingStatus());

        if (notificationEvents.isEmpty()) return false;

        for (var notificationEvent : notificationEvents) {
            eventProcessor.sendEvent(notificationEvent);
        }

        return true;
    }
}
