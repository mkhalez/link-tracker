package backend.academy.linktracker.bot.service.handlers.implementation;

import backend.academy.linktracker.bot.infrastructure.dto.ValKeyLinkDto;
import backend.academy.linktracker.bot.service.handlers.AbstractCommandHandler;
import backend.academy.linktracker.bot.service.handlers.implementation.sender.LinksClientService;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.grpc.StatusRuntimeException;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class ListHandler extends AbstractCommandHandler {
    private final LinksClientService getLinksService;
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
            List<ValKeyLinkDto> valKeyLinks = getLinksService.getLinks(id, tag);

            String response = valKeyLinks.stream()
                    .filter(linkObject -> tag == null || linkObject.getTags().contains(tag))
                    .filter(Objects::nonNull)
                    .map(ValKeyLinkDto::getLink)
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
        } catch (StatusRuntimeException e) {
            return handleException(NAME, id, e);
        } catch (CallNotPermittedException e) {
            return handleCallNotPermittedException(NAME, id, e);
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
