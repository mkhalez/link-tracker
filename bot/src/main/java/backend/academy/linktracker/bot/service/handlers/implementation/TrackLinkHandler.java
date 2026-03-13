package backend.academy.linktracker.bot.service.handlers.implementation;

import backend.academy.linktracker.bot.client.ScrapperClient;
import backend.academy.linktracker.bot.client.dto.AddLinkRequest;
import backend.academy.linktracker.bot.client.dto.ApiErrorResponse;
import backend.academy.linktracker.bot.service.handlers.CommandHandler;
import backend.academy.linktracker.bot.domain.models.UserDomain;
import backend.academy.linktracker.bot.domain.models.UserState;
import backend.academy.linktracker.bot.domain.repositories.IContextRepository;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;

@Service
@Slf4j
public class TrackLinkHandler implements CommandHandler {
    private final IContextRepository repository;
    private final ScrapperClient scrapperClient;
    private static final String NAME = "/track";
    private static final String DESCRIPTION = "Начать отслеживание ссылки";
    private static final String LINK_REQUEST = "Укажите ссылку на ресурс";
    private static final String TAGS_REQUEST = "При желании введите теги описывающие ресурс через запятую, если не хотите описывать ресурс тегами - введите *(звездочка)";
    private static final String SUCCESS_MESSAGE = "Последний добавленный ресурс теперь отслеживается";
    private static final String UNDEFINED_STAGE = "Не распознанное состояние";

    public TrackLinkHandler(IContextRepository repository, ScrapperClient scrapperClient) {
        this.repository = repository;
        this.scrapperClient = scrapperClient;
    }

    @Override
    public String getCommand() {
        return NAME;
    }

    @Override
    public String getDescription() {
        return DESCRIPTION;
    }

    @Override
    public SendMessage handle(Update update) {
        UserDomain context = repository.getContext(update.message().chat().id());

        return switch (context.state()) {
            case DEFAULT -> handleDefaultState(update);
            case WAITING_FOR_LINK -> handleWaitingLinkState(update);
            case WAITING_FOR_TAGS -> handleWaitingTagsState(update);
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
        repository.updateState(update.message().chat().id(), UserState.WAITING_FOR_LINK, null, NAME);
        log.atInfo()
            .addKeyValue("command", NAME)
            .addKeyValue("status", UserState.DEFAULT)
            .log();
        return new SendMessage((long)update.message().chat().id(), LINK_REQUEST);
    }

    private SendMessage handleWaitingLinkState(Update update) {
        String link = update.message().text();
        repository.updateState(
                update.message().chat().id(),
                UserState.WAITING_FOR_TAGS,
                link,
                NAME);
        log.atInfo()
            .addKeyValue("command", NAME)
            .addKeyValue("status", UserState.WAITING_FOR_LINK)
            .log();
        return new SendMessage((long)update.message().chat().id(), TAGS_REQUEST);
    }

    private SendMessage handleWaitingTagsState(Update update) {
        long id = update.message().chat().id();
        String text = update.message().text();
        List<String> tags = new ArrayList<>();

        if (!text.equals("*")) {
            Arrays.stream(text.split(",")).forEach(tag -> tags.add(tag.trim()));
        }

        UserDomain userDomain = repository.getContext(id);
        AddLinkRequest addLinkRequest = new AddLinkRequest(userDomain.temporaryLink(), tags);
        try {
            scrapperClient.registerLink(id,addLinkRequest);
            log.atInfo()
                .addKeyValue("chat_id", id)
                .addKeyValue("command", NAME)
                .addKeyValue("response", SUCCESS_MESSAGE)
                .log();
            return new SendMessage(id, SUCCESS_MESSAGE);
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
}
