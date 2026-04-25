package backend.academy.linktracker.scrapper.clients;

import backend.academy.linktracker.scrapper.clients.dto.LastUpdateAnswerStackOverflow;
import backend.academy.linktracker.scrapper.clients.dto.LastUpdateStackOverflowActivity;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;
import java.time.OffsetDateTime;
import java.util.List;

public interface StackOverflowClient {

    @GetExchange("/{ids}/answers?site={site}&key={key}&pagesize={pagesize}&order={order}&sort={sort}&filter={filter}")
    LastUpdateStackOverflowActivity getLastAnswerUpdate(@PathVariable String ids,
                                                            @RequestParam int page,
                                                            @RequestParam("fromdate") long fromDate);
}
