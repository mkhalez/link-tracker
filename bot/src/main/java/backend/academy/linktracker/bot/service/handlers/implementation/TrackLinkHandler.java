package backend.academy.linktracker.bot.service.handlers.implementation;

import backend.academy.linktracker.bot.domain.models.UserDomain;
import backend.academy.linktracker.bot.domain.models.UserState;
import backend.academy.linktracker.bot.domain.repositories.ContextRepository;
import backend.academy.linktracker.bot.openapi.client.api.ScrapperClientApi;
import backend.academy.linktracker.bot.openapi.client.model.AddLinkRequest;
import backend.academy.linktracker.bot.service.handlers.AbstractCommandHandler;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;

@Service
@Slf4j
public class TrackLinkHandler extends AbstractCommandHandler {
    private final ContextRepository repository;
    private final ScrapperClientApi scrapperClient;
    private static final String NAME = "/track";
    private static final String DESCRIPTION = "Начать отслеживание ссылки";
    private static final String LINK_REQUEST = "Укажите ссылку на ресурс";
    private static final String TAGS_REQUEST =
            "При желании введите теги описывающие ресурс через запятую, если не хотите описывать ресурс тегами - введите *(звездочка)";
    private static final String SUCCESS_MESSAGE = "Последний добавленный ресурс теперь отслеживается";
    private static final String UNDEFINED_STAGE = "Не распознанное состояние";
    private static final String TEXT_IS_NOT_LINK_OF_GITHUB_OR_STACKOVERFLOW =
            "Введенный текст не является ссылкой от github или stackoverflow";

    public TrackLinkHandler(ContextRepository repository, ScrapperClientApi scrapperClient) {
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
                yield new SendMessage((long) update.message().chat().id(), UNDEFINED_STAGE);
            }
        };
    }

    private SendMessage handleDefaultState(Update update) {
        repository.updateState(update.message().chat().id(), UserState.WAITING_FOR_LINK, null, NAME);
        log.atInfo()
                .addKeyValue("command", NAME)
                .addKeyValue("status", UserState.DEFAULT)
                .log();
        return new SendMessage((long) update.message().chat().id(), LINK_REQUEST);
    }

    private SendMessage handleWaitingLinkState(Update update) {
        String link = update.message().text();
        long id = update.message().chat().id();
        try {
            repository.updateState(update.message().chat().id(), UserState.WAITING_FOR_TAGS, new URI(link), NAME);
            log.atInfo()
                    .addKeyValue("command", NAME)
                    .addKeyValue("status", UserState.WAITING_FOR_LINK)
                    .log();
            return new SendMessage((long) update.message().chat().id(), TAGS_REQUEST);
        } catch (URISyntaxException e) {
            log.atError()
                    .addKeyValue("description", TEXT_IS_NOT_LINK_OF_GITHUB_OR_STACKOVERFLOW)
                    .addKeyValue("stacktrace", e.getStackTrace())
                    .log();
            e.printStackTrace();

            return new SendMessage(id, TEXT_IS_NOT_LINK_OF_GITHUB_OR_STACKOVERFLOW);
        }
    }

    private SendMessage handleWaitingTagsState(Update update) {
        long id = update.message().chat().id();
        String text = update.message().text();
        Set<String> tags = new HashSet<>();

        if (!text.equals("*")) {
            Arrays.stream(text.split(",")).forEach(tag -> tags.add(tag.trim()));
        }

        UserDomain userDomain = repository.getContext(id);
        try {
            AddLinkRequest addLinkRequest = new AddLinkRequest()
                    .link(userDomain.temporaryLink())
                    .tags(tags.stream().toList());
            scrapperClient.registerLink(id, addLinkRequest);
            log.atInfo()
                    .addKeyValue("chat_id", id)
                    .addKeyValue("command", NAME)
                    .addKeyValue("response", SUCCESS_MESSAGE)
                    .log();
            return new SendMessage(id, SUCCESS_MESSAGE);
        } catch (HttpClientErrorException e) {
            return handleException(NAME, id, e, TEXT_IS_NOT_LINK_OF_GITHUB_OR_STACKOVERFLOW);
        } finally {
            repository.reset(id);
        }
    }
}
