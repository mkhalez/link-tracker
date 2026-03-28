package backend.academy.linktracker.bot.service.handlers.implementation;

import backend.academy.linktracker.bot.domain.models.UserDomain;
import backend.academy.linktracker.bot.domain.models.UserState;
import backend.academy.linktracker.bot.domain.repositories.ContextRepository;
import backend.academy.linktracker.bot.openapi.client.api.ScrapperClientApi;
import backend.academy.linktracker.bot.openapi.client.model.LinkResponse;
import backend.academy.linktracker.bot.openapi.client.model.RemoveLinkRequest;
import backend.academy.linktracker.bot.service.handlers.AbstractCommandHandler;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import java.net.URI;
import java.net.URISyntaxException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;

@Service
@Slf4j
public class UntrackHandler extends AbstractCommandHandler {
    private final ContextRepository repository;
    private final ScrapperClientApi scrapperClient;
    private static final String NAME = "/untrack";
    private static final String DESCRIPTION = "Удалить отслеживаемую ссылку";
    private static final String LINK_REQUEST = "Введите ссылку, которую не надо больше отслеживать";
    private static final String LINK_RESPONSE = "Данная ссылка больше не отслеживается: ";
    private static final String UNDEFINED_STAGE = "Не распознанное состояние";
    private static final String TEXT_IS_NOT_LINK = "Введенный текст не является ссылкой";

    public UntrackHandler(ContextRepository repository, ScrapperClientApi scrapperClient) {
        this.repository = repository;
        this.scrapperClient = scrapperClient;
    }

    @Override
    public SendMessage handle(Update update) {
        UserDomain context = repository.getContext(update.message().chat().id());

        return switch (context.state()) {
            case UserState.DEFAULT -> handleDefaultState(update);
            case UserState.WAITING_FOR_LINK -> handleWaitingLinkState(update);

            default -> {
                log.atError()
                        .addKeyValue("context state", context.state())
                        .addKeyValue("action", "was not recognized")
                        .log();
                yield new SendMessage((long) update.message().chat().id(), UNDEFINED_STAGE);
            }
        };
    }

    private SendMessage handleDefaultState(Update update) {
        long chatId = update.message().chat().id();
        repository.updateState(chatId, UserState.WAITING_FOR_LINK, null, NAME);
        log.atInfo()
                .addKeyValue("command", NAME)
                .addKeyValue("status", UserState.DEFAULT)
                .log();
        return new SendMessage(chatId, LINK_REQUEST);
    }

    private SendMessage handleWaitingLinkState(Update update) {
        long id = update.message().chat().id();
        String link = update.message().text();
        try {
            RemoveLinkRequest removeLinkRequest = new RemoveLinkRequest().link(new URI(link));
            LinkResponse linkResponse =
                    scrapperClient.stopTrack(id, removeLinkRequest).getBody();
            log.atInfo()
                    .addKeyValue("command", NAME)
                    .addKeyValue("status", UserState.DEFAULT)
                    .addKeyValue("response", LINK_RESPONSE)
                    .log();
            return new SendMessage(id, LINK_RESPONSE + linkResponse.getUrl());
        } catch (HttpClientErrorException e) {
            return handleException(NAME, id, e);
        } catch (URISyntaxException e) {
            log.atError()
                    .addKeyValue("description", TEXT_IS_NOT_LINK)
                    .addKeyValue("stacktrace", e.getStackTrace())
                    .log();
            e.printStackTrace();

            return new SendMessage(id, TEXT_IS_NOT_LINK);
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
