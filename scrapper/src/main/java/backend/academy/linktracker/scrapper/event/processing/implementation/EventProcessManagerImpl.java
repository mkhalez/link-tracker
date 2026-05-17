package backend.academy.linktracker.scrapper.event.processing.implementation;

import backend.academy.linktracker.scrapper.domain.jpa.entity.NotificationEventEntity;
import backend.academy.linktracker.scrapper.domain.repositories.NotificationEventRepository;
import backend.academy.linktracker.scrapper.event.processing.EventProcessor;
import backend.academy.linktracker.scrapper.event.processing.properties.ProcessingProperties;
import backend.academy.linktracker.scrapper.properties.NotificationEventProperties;
import java.time.OffsetDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class EventProcessManagerImpl {
    private final NotificationEventRepository notificationEventRepository;
    private final ProcessingProperties processingProperties;
    private final EventProcessor eventProcessor;
    private final NotificationEventProperties notificationEventProperties;

    @Scheduled(
            fixedDelayString = "${app.scheduler.pooling.database.delay}",
            initialDelayString = "${app.scheduler.pooling.database.initial-delay}")
    public void processEvents() {
        int count = 0;
        while (count < processingProperties.getMaxPageNumber()) {
            List<NotificationEventEntity> notificationEvents = notificationEventRepository.getEvents(
                    processingProperties.getEventLimit(),
                    OffsetDateTime.now(),
                    notificationEventProperties.getPendingStatus());

            if (notificationEvents.isEmpty()) return;

            for (var notificationEvent : notificationEvents) {
                eventProcessor.sendEvent(notificationEvent);
            }
            count++;
        }
    }
}
