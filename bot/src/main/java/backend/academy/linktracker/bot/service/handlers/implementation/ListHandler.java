package backend.academy.linktracker.bot.service.handlers.implementation;

import backend.academy.linktracker.bot.domain.repositories.ContextRepository;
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
    private final ContextRepository repository;
    private final ScrapperClientApi scrapperClient;
    private static final String NAME = "/list";
    private static final String DESCRIPTION = "Список отслеживаемых ссылок, опциональный второй параметр - тег";
    private static final String LINKS_RESPONSE = "Список отслеживаемых ссылок:";
    private static final String NO_LINKS = "Список отслеживаемых ссылок пуст";
    private static final int TWO_OBJECT_IN_MESSAGE_LINK_AND_TAG = 2;
    private static final int INDEX_OF_TAG = 1;
    private static final String ERROR_MESSAGE_FAIL_TO_GET_LIST_OF_CHAT_ID = "ошибка обработки чата";

    public ListHandler(ContextRepository repository, ScrapperClientApi scrapperClientApi) {
        this.repository = repository;
        this.scrapperClient = scrapperClientApi;
    }

    @Override
    public SendMessage handle(Update update) {
        long id = update.message().chat().id();
        String[] objects = update.message().text().split(" ");
        String tag = objects.length >= TWO_OBJECT_IN_MESSAGE_LINK_AND_TAG ? objects[INDEX_OF_TAG] : null;

        try {
            List<LinkResponse> links = scrapperClient.getLinks(id).getBody().getLinks();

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
