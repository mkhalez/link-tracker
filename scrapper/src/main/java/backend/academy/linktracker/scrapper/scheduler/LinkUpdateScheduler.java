package backend.academy.linktracker.scrapper.scheduler;

import backend.academy.linktracker.scrapper.services.ILinkUpdaterService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;

@AllArgsConstructor
@Slf4j
@Component
public class LinkUpdateScheduler {
    private ILinkUpdaterService linkUpdaterService;

    @Scheduled(fixedDelayString = "${app.scheduler.interval}", initialDelay=1000)
    public void update() {
        linkUpdaterService.update();
    }
}
