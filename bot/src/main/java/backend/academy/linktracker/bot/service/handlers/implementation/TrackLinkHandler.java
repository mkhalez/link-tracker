package backend.academy.linktracker.bot.service.handlers.implementation;

import backend.academy.linktracker.bot.domain.models.UserDomain;
import backend.academy.linktracker.bot.domain.models.UserState;
import backend.academy.linktracker.bot.domain.repositories.ContextRepository;
import backend.academy.linktracker.bot.service.handlers.AbstractCommandHandler;
import backend.academy.linktracker.bot.service.validation.Validator;
import backend.academy.linktracker.grpc.scrapper.AddLinkRequest;
import backend.academy.linktracker.grpc.scrapper.LinkResponse;
import backend.academy.linktracker.grpc.scrapper.LinkServiceGrpc;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;
import io.grpc.StatusRuntimeException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;

@Service
@Slf4j
public class TrackLinkHandler extends AbstractCommandHandler {
    private final ContextRepository repository;
    private final LinkServiceGrpc.LinkServiceBlockingStub linkServiceBlockingStub;
    private final Validator linkValidator;
    private static final String NAME = "/track";
    private static final String DESCRIPTION = "Начать отслеживание ссылки";
    private static final String LINK_REQUEST = "Укажите ссылку на ресурс";
    private static final String TAGS_REQUEST =
            "При желании введите теги описывающие ресурс через запятую, если не хотите описывать ресурс тегами - введите *(звездочка)";
    private static final String SUCCESS_MESSAGE = "Данная ссылка теперь отслеживается: ";
    private static final String UNDEFINED_STAGE = "Не распознанное состояние";
    private static final String TEXT_IS_NOT_LINK_OF_GITHUB_OR_STACKOVERFLOW = "Введенный текст не является ссылкой, ведущей на github или stackoverflow";

    public TrackLinkHandler(ContextRepository repository,
                            LinkServiceGrpc.LinkServiceBlockingStub linkServiceBlockingStub,
                            Validator linkValidator) {
        this.repository = repository;
        this.linkServiceBlockingStub = linkServiceBlockingStub;
        this.linkValidator = linkValidator;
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

        if (!linkValidator.validate(link)) {
            log.atError()
                .addKeyValue("chat id", id)
                .addKeyValue("text", link)
                .addKeyValue("description", TEXT_IS_NOT_LINK_OF_GITHUB_OR_STACKOVERFLOW)
                .log();

            return new SendMessage(id, TEXT_IS_NOT_LINK_OF_GITHUB_OR_STACKOVERFLOW);
        } else {
            repository.updateState(update.message().chat().id(), UserState.WAITING_FOR_TAGS, URI.create(link), NAME);
            log.atInfo()
                .addKeyValue("command", NAME)
                .addKeyValue("status", UserState.WAITING_FOR_LINK)
                .log();
            return new SendMessage((long) update.message().chat().id(), TAGS_REQUEST);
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
            AddLinkRequest addLinkRequest = AddLinkRequest.newBuilder()
                    .setLink(userDomain.temporaryLink().toString())
                    .addAllTags(tags.stream().toList())
                    .setChatId(id)
                    .build();
            LinkResponse linkResponse = linkServiceBlockingStub.registerLink(addLinkRequest);
            String finalMessage = SUCCESS_MESSAGE + linkResponse.getUrl();
            log.atInfo()
                    .addKeyValue("chat_id", id)
                    .addKeyValue("command", NAME)
                    .addKeyValue("response", finalMessage)
                    .log();
            return new SendMessage(id, finalMessage);
        } catch (StatusRuntimeException e) {
            return handleException(NAME, id, e);
        } finally {
            repository.reset(id);
        }
    }
}
