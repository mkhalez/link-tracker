package backend.academy.linktracker.bot.service.handlers.implementation;

import backend.academy.linktracker.bot.domain.models.UserDomain;
import backend.academy.linktracker.bot.domain.models.UserState;
import backend.academy.linktracker.bot.domain.repositories.ContextRepository;
import backend.academy.linktracker.bot.service.handlers.AbstractCommandHandler;
import backend.academy.linktracker.bot.service.handlers.implementation.sender.LinksClientService;
import backend.academy.linktracker.bot.service.validation.Validator;
import backend.academy.linktracker.grpc.scrapper.LinkResponse;
import backend.academy.linktracker.grpc.scrapper.RemoveLinkRequest;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.grpc.StatusRuntimeException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class UntrackHandler extends AbstractCommandHandler {
    private final ContextRepository repository;
    private final LinksClientService linksClientService;
    private final Validator linkValidator;
    private static final String NAME = "/untrack";
    private static final String DESCRIPTION = "Удалить отслеживаемую ссылку";
    private static final String LINK_REQUEST = "Введите ссылку, которую не надо больше отслеживать";
    private static final String LINK_RESPONSE = "Данная ссылка больше не отслеживается: ";
    private static final String UNDEFINED_STAGE = "Не распознанное состояние";
    private static final String TEXT_IS_NOT_LINK_OF_GITHUB_OR_STACKOVERFLOW =
            "Введенный текст не является ссылкой, ведущей на github или stackoverflow";

    public UntrackHandler(@Qualifier("faultTolerantContextRepository") ContextRepository repository,
                          LinksClientService linksClientService,
                          Validator linkValidator) {
        this.repository = repository;
        this.linksClientService = linksClientService;
        this.linkValidator = linkValidator;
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

        if (!linkValidator.validate(link)) {
            log.atError()
                    .addKeyValue("chat id", id)
                    .addKeyValue("text", link)
                    .addKeyValue("description", TEXT_IS_NOT_LINK_OF_GITHUB_OR_STACKOVERFLOW)
                    .log();

            return new SendMessage(id, TEXT_IS_NOT_LINK_OF_GITHUB_OR_STACKOVERFLOW);
        }

        try {
            RemoveLinkRequest removeLinkRequest =
                    RemoveLinkRequest.newBuilder().setLink(link).setChatId(id).build();

            LinkResponse linkResponse = linksClientService.removeLink(removeLinkRequest, id);
            log.atInfo()
                    .addKeyValue("command", NAME)
                    .addKeyValue("status", UserState.DEFAULT)
                    .addKeyValue("response", LINK_RESPONSE)
                    .log();
            return new SendMessage(id, LINK_RESPONSE + linkResponse.getUrl());
        } catch (CallNotPermittedException e) {
            return handleCallNotPermittedException(NAME, id, e);
        } catch (StatusRuntimeException e) {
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
