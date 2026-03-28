package backend.academy.linktracker.bot.service.handlers.implementation;

import backend.academy.linktracker.bot.domain.repositories.IContextRepository;
import backend.academy.linktracker.bot.openapi.client.api.ScrapperClientApi;
import backend.academy.linktracker.bot.openapi.client.model.LinkResponse;
import backend.academy.linktracker.bot.service.handlers.AbstractCommandHandler;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import java.net.URI;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;

@Service
@Slf4j
public class ListHandler extends AbstractCommandHandler {
    private final IContextRepository repository;
    private final ScrapperClientApi scrapperClient;
    private static final String NAME = "/list";
    private static final String DESCRIPTION = "Список отслеживаемых ссылок, опциональный второй параметр - тег";
    private static final String LINKS_RESPONSE = "Список отслеживаемых ссылок:";
    private static final String NO_LINKS = "Список отслеживаемых ссылок пуст";

    public ListHandler(IContextRepository repository, ScrapperClientApi scrapperClientApi) {
        this.repository = repository;
        this.scrapperClient = scrapperClientApi;
    }

    @Override
    public SendMessage handle(Update update) {
        long id = update.message().chat().id();
        String[] objects = update.message().text().split(" ");
        String tag = objects.length >= 2 ? objects[1] : null;

        try {
            List<LinkResponse> links = scrapperClient.linksGet(id).getBody().getLinks();

            String response = links.stream()
                .filter(linkObject -> tag == null || linkObject.getTags().contains(tag))
                .map(LinkResponse::getUrl)
                .filter(Objects::nonNull)
                .map(URI::toString)
                .collect(Collectors.joining("\n"));

            if (response.isBlank()) {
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
            return handleException(NAME, id, e);
        } finally {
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
