package backend.academy.linktracker.bot.service;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.PostExchange;

public interface ScrapperClient {
    @PostExchange("/tg-chat/{id}")
    String registerChat(@PathVariable long id);
}
