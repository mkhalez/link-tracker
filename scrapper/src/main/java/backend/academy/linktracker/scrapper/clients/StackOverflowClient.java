package backend.academy.linktracker.scrapper.clients;

import backend.academy.linktracker.scrapper.clients.dto.LastUpdateStackOverflowActivity;
import backend.academy.linktracker.scrapper.clients.dto.LastUpdateStackOverflowItem;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;
import java.util.List;

@HttpExchange("/questions")
public interface StackOverflowClient {
    @GetExchange("/{ids}?site={site}&key={key}")
    LastUpdateStackOverflowActivity getLastUpdate(@PathVariable String ids);
}
