package backend.academy.linktracker.bot.service.handlers.implementation;

import backend.academy.linktracker.bot.client.ScrapperClient;
import backend.academy.linktracker.bot.client.dto.ApiErrorResponse;
import backend.academy.linktracker.bot.client.dto.LinkResponse;
import backend.academy.linktracker.bot.client.dto.RemoveLinkRequest;
import backend.academy.linktracker.bot.domain.models.UserDomain;
import backend.academy.linktracker.bot.domain.models.UserState;
import backend.academy.linktracker.bot.domain.repositories.IContextRepository;
import backend.academy.linktracker.bot.service.handlers.CommandHandler;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;

@Service
@Slf4j
public class UntrackHandler implements CommandHandler {
    private final IContextRepository repository;
    private final ScrapperClient scrapperClient;
    private static final String NAME = "/untrack";
    private static final String DESCRIPTION = "Удалить отслеживаемую ссылку";
    private static final String LINK_REQUEST = "Введите ссылку, которую не надо больше отслеживать";
    private static final String LINK_RESPONSE = "Данная ссылка больше не отслеживается: ";
    private static final String UNDEFINED_STAGE = "Не распознанное состояние";

    public UntrackHandler(IContextRepository repository, ScrapperClient scrapperClient) {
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
                yield  new SendMessage((long)update.message().chat().id(), UNDEFINED_STAGE);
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
        RemoveLinkRequest removeLinkRequest = new RemoveLinkRequest(link);
        try {
            LinkResponse linkResponse = scrapperClient.stopTrack(id, removeLinkRequest);
            log.atInfo()
                .addKeyValue("command", NAME)
                .addKeyValue("status", UserState.DEFAULT)
                .addKeyValue("response", LINK_RESPONSE)
                .log();
            return new SendMessage(id, LINK_RESPONSE + linkResponse.url());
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
