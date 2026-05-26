package backend.academy.linktracker.bot.service.handlers.implementation;

import backend.academy.linktracker.bot.service.handlers.implementation.sender.GetLinksService;
import backend.academy.linktracker.bot.service.handlers.AbstractCommandHandler;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import io.grpc.StatusRuntimeException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class ListHandler extends AbstractCommandHandler {
    private final GetLinksService getLinksService;
    private static final String NAME = "/list";
    private static final String DESCRIPTION = "Список отслеживаемых ссылок, опциональный второй параметр - тег";
    private static final String LINKS_RESPONSE = "Список отслеживаемых ссылок:";
    private static final String NO_LINKS = "Список отслеживаемых ссылок пуст";
    private static final int TWO_OBJECT_IN_MESSAGE_LINK_AND_TAG = 2;
    private static final int INDEX_OF_TAG = 1;

    @Override
    public SendMessage handle(Update update) {
        long id = update.message().chat().id();
        String[] objects = update.message().text().split(" ");
        String tag = objects.length >= TWO_OBJECT_IN_MESSAGE_LINK_AND_TAG ? objects[INDEX_OF_TAG] : null;

        try {
            String response = getLinksService.getLinks(id, tag);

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
        } catch (StatusRuntimeException e) {
            return handleException(NAME, id, e);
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
