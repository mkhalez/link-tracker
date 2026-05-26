package backend.academy.linktracker.bot.service.handlers.implementation;

import backend.academy.linktracker.bot.domain.models.UserDomain;
import backend.academy.linktracker.bot.domain.repositories.ContextRepository;
import backend.academy.linktracker.bot.service.handlers.AbstractCommandHandlerWithState;
import backend.academy.linktracker.bot.service.handlers.implementation.sender.RegisterLinkService;
import backend.academy.linktracker.bot.service.handlers.TagUtil;
import backend.academy.linktracker.bot.service.validation.Validator;
import backend.academy.linktracker.grpc.scrapper.AddLinkRequest;
import backend.academy.linktracker.grpc.scrapper.LinkResponse;
import backend.academy.linktracker.grpc.scrapper.LinkServiceGrpc;
import backend.academy.linktracker.grpc.scrapper.TagServiceGrpc;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import io.grpc.StatusRuntimeException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class TrackLinkHandler extends AbstractCommandHandlerWithState {
    private final RegisterLinkService registerLinkService;
    private static final String NAME = "/track";
    private static final String DESCRIPTION = "Начать отслеживание ссылки";
    private static final String TAGS_REQUEST =
            "При желании введите теги описывающие ресурс через запятую, если не хотите описывать ресурс тегами - введите *(звездочка)";
    private static final String SUCCESS_MESSAGE = "Данная ссылка теперь отслеживается: ";

    public TrackLinkHandler(
            ContextRepository repository,
            TagServiceGrpc.TagServiceBlockingStub tagServiceBlockingStub,
            Validator linkValidator,
            TagUtil tagUtil,
            LinkServiceGrpc.LinkServiceBlockingStub linkServiceBlockingStub,
            RegisterLinkService registerLinkService) {

        super(repository, linkValidator, NAME, DESCRIPTION, TAGS_REQUEST, tagUtil, tagServiceBlockingStub);
        this.registerLinkService = registerLinkService;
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
            LinkResponse linkResponse = registerLinkService.registerLink(addLinkRequest, id);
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
