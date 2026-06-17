package backend.academy.linktracker.bot.service.handlers.implementation;

import backend.academy.linktracker.bot.domain.models.UserDomain;
import backend.academy.linktracker.bot.domain.repositories.ContextRepository;
import backend.academy.linktracker.bot.service.handlers.AbstractCommandHandlerWithState;
import backend.academy.linktracker.bot.service.handlers.TagUtil;
import backend.academy.linktracker.bot.service.handlers.implementation.sender.LinksClientService;
import backend.academy.linktracker.bot.service.handlers.implementation.sender.TagsClientService;
import backend.academy.linktracker.bot.service.validation.Validator;
import backend.academy.linktracker.grpc.scrapper.AddLinkRequest;
import backend.academy.linktracker.grpc.scrapper.LinkResponse;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.grpc.StatusRuntimeException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class TrackLinkHandler extends AbstractCommandHandlerWithState {
    private final LinksClientService linksClientService;
    private static final String NAME = "/track";
    private static final String DESCRIPTION = "Начать отслеживание ссылки";
    private static final String TAGS_REQUEST =
            "При желании введите теги описывающие ресурс через запятую, если не хотите описывать ресурс тегами - введите *(звездочка)";
    private static final String SUCCESS_MESSAGE = "Данная ссылка теперь отслеживается: ";

    public TrackLinkHandler(
            @Qualifier("faultTolerantContextRepository") ContextRepository repository,
            TagsClientService tagsClientService,
            Validator linkValidator,
            TagUtil tagUtil,
            LinksClientService registerLinkService) {

        super(repository, linkValidator, NAME, DESCRIPTION, TAGS_REQUEST, tagUtil, tagsClientService);
        this.linksClientService = registerLinkService;
    }

    protected SendMessage handleWaitingTagsState(Update update) {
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
            LinkResponse linkResponse = linksClientService.registerLink(addLinkRequest, id);
            String finalMessage = SUCCESS_MESSAGE + linkResponse.getUrl();
            log.atInfo()
                    .addKeyValue("chat_id", id)
                    .addKeyValue("command", NAME)
                    .addKeyValue("response", finalMessage)
                    .log();
            return new SendMessage(id, finalMessage);
        } catch (StatusRuntimeException e) {
            return handleException(NAME, id, e);
        } catch (CallNotPermittedException e) {
            return handleCallNotPermittedException(name, id, e);
        } finally {
            repository.reset(id);
        }
    }
}
