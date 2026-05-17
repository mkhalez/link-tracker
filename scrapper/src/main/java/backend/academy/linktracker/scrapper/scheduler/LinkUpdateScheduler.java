package backend.academy.linktracker.scrapper.scheduler;

import backend.academy.linktracker.scrapper.services.LinkUpdaterService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@AllArgsConstructor
@Slf4j
@Component
public class LinkUpdateScheduler {
    private LinkUpdaterService linkUpdaterService;

    @Scheduled(
            fixedDelayString = "${app.scheduler.pooling.external.service.delay}",
            initialDelayString = "${app.scheduler.pooling.external.service.initial-delay}")
    public void update() {
        linkUpdaterService.update();
    }
}
