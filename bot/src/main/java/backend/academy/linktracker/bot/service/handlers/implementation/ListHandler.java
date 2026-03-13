package backend.academy.linktracker.bot.service.handlers.implementation;

import backend.academy.linktracker.bot.client.ScrapperClient;
import backend.academy.linktracker.bot.client.dto.ApiErrorResponse;
import backend.academy.linktracker.bot.client.dto.LinkResponse;
import backend.academy.linktracker.bot.domain.repositories.IContextRepository;
import backend.academy.linktracker.bot.service.handlers.CommandHandler;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import java.util.List;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;

@Service
@Slf4j
public class ListHandler implements CommandHandler {
    private final IContextRepository repository;
    private final ScrapperClient scrapperClient;
    private static final String NAME = "/list";
    private static final String DESCRIPTION = "Список отслеживаемых ссылок, опциональный второй параметр - тег";
    private static final String LINKS_RESPONSE = "Список отслеживаемых ссылок:";
    private static final String NO_LINKS = "Список отслеживаемых ссылок пуст";

    public ListHandler(IContextRepository repository, ScrapperClient scrapperClient) {
        this.repository = repository;
        this.scrapperClient = scrapperClient;
    }

    @Override
    public SendMessage handle(Update update) {
        long id = update.message().chat().id();
        String[] objects = update.message().text().split(" ");
        String tag = objects.length >= 2 ? objects[1] : null;

        try {
            List<LinkResponse> links = scrapperClient.getLinks(id).links();

            String response = links.stream()
                    .filter(linkObject -> tag == null || linkObject.tags().contains(tag))
                    .map(LinkResponse::url)
                    .collect(Collectors.joining("\n"));

            if(response.isBlank()) {
                log.atInfo()
                    .addKeyValue("command", NAME)
                    .addKeyValue("response", NO_LINKS)
                    .log();
                return new SendMessage(id, NO_LINKS);
            } else {
                response = LINKS_RESPONSE + "\n" + response;
                log.atInfo()
                    .addKeyValue("command", NAME)
                    .addKeyValue("response", response)
                    .log();
                return new SendMessage(id, response);
            }
        } catch (HttpClientErrorException e) {
            ApiErrorResponse apiErrorResponse = e.getResponseBodyAs(ApiErrorResponse.class);
            log.atError()
                .addKeyValue("command", NAME)
                .addKeyValue("description", apiErrorResponse.description())
                .addKeyValue("status code", apiErrorResponse.code())
                .addKeyValue("exception name", apiErrorResponse.exceptionName())
                .addKeyValue("stacktrace", apiErrorResponse.stacktrace())
                .log();
            return new SendMessage(id, apiErrorResponse.description());
        } finally{
           repository.reset(id);
        }
    }

    @Override
    public String getCommand() {
        return NAME;
    }

    @Override
    public String getDescription() {
        return DESCRIPTION;
    }
}
