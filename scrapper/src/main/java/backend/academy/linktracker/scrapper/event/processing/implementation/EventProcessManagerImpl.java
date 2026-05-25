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
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class EventProcessManagerImpl {
    private final ProcessingProperties processingProperties;
    private final BatchEventProcessor batchEventProcessor;
    @Scheduled(
            fixedDelayString = "${app.scheduler.pooling.database.delay}",
            initialDelayString = "${app.scheduler.pooling.database.initial-delay}")
    public void processEvents() {
        int count = 0;
        boolean hasValue = true;

        while (count < processingProperties.getMaxPageNumber() && hasValue) {
            hasValue = batchEventProcessor.processNextBatch();
            count++;
        }
    }
}
