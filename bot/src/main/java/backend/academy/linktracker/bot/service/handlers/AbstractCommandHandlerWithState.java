package backend.academy.linktracker.bot.service.handlers;

import backend.academy.linktracker.bot.domain.models.UserDomain;
import backend.academy.linktracker.bot.domain.models.UserState;
import backend.academy.linktracker.bot.domain.repositories.ContextRepository;
import backend.academy.linktracker.bot.service.handlers.implementation.sender.TagsClientService;
import backend.academy.linktracker.bot.service.validation.Validator;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import java.net.URI;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;

@Slf4j
public abstract class AbstractCommandHandlerWithState extends AbstractCommandHandler {
    protected final TagUtil tagUtil;
    protected final TagsClientService tagsClientService;
    protected final ContextRepository repository;
    protected final Validator linkValidator;
    protected static final String LINK_REQUEST = "Укажите ссылку на ресурс";
    protected static final String UNDEFINED_STAGE = "Не распознанное состояние";
    protected static final String TEXT_IS_NOT_LINK_OF_GITHUB_OR_STACKOVERFLOW =
            "Введенный текст не является ссылкой, ведущей на github или stackoverflow";
    protected String tagsRequest;
    protected String name;
    protected String description;

    public AbstractCommandHandlerWithState(
            @Qualifier("faultTolerantContextRepository") ContextRepository repository,
            Validator linkValidator,
            String name,
            String description,
            String tagsRequest,
            TagUtil tagUtil,
            TagsClientService tagsClientService) {
        this.repository = repository;
        this.linkValidator = linkValidator;
        this.name = name;
        this.description = description;
        this.tagsRequest = tagsRequest;
        this.tagUtil = tagUtil;
        this.tagsClientService = tagsClientService;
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
        repository.updateState(update.message().chat().id(), UserState.WAITING_FOR_LINK, null, name);
        log.atInfo()
                .addKeyValue("command", name)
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
            repository.updateState(update.message().chat().id(), UserState.WAITING_FOR_TAGS, URI.create(link), name);
            log.atInfo()
                    .addKeyValue("command", name)
                    .addKeyValue("status", UserState.WAITING_FOR_LINK)
                    .log();
            return new SendMessage((long) update.message().chat().id(), tagsRequest);
        }
    }

    protected abstract SendMessage handleWaitingTagsState(Update update);

    @Override
    public String getDescription() {
        return description;
    }

    @Override
    public String getCommand() {
        return name;
    }
}
