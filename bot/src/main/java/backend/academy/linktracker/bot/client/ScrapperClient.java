package backend.academy.linktracker.bot.client;

import backend.academy.linktracker.bot.client.dto.AddLinkRequest;
import backend.academy.linktracker.bot.client.dto.LinkResponse;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.service.annotation.PostExchange;

public interface ScrapperClient {
    @PostExchange("/tg-chat/{id}")
    String registerChat(@PathVariable long id);

    @PostExchange("/links")
    LinkResponse registerLink(
        @RequestHeader("Tg-Chat-Id") long id,
        @RequestBody AddLinkRequest addLinkRequest);
}
