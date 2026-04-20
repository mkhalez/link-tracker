package backend.academy.linktracker.bot.service.handlers.implementation;

import backend.academy.linktracker.bot.domain.models.UserDomain;
import backend.academy.linktracker.bot.domain.repositories.ContextRepository;
import backend.academy.linktracker.bot.service.handlers.AbstractCommandHandlerWithState;
import backend.academy.linktracker.bot.service.handlers.TagUtil;
import backend.academy.linktracker.bot.service.validation.Validator;
import backend.academy.linktracker.grpc.scrapper.LinkResponse;
import backend.academy.linktracker.grpc.scrapper.TagServiceGrpc;
import backend.academy.linktracker.grpc.scrapper.TagsAddRequest;
import backend.academy.linktracker.grpc.scrapper.TagsRemoveRequest;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import io.grpc.StatusRuntimeException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

@Service
@Slf4j
public class RemoveTagsHandler extends AbstractCommandHandlerWithState {
    private final TagUtil tagUtil;
    private final TagServiceGrpc.TagServiceBlockingStub tagServiceBlockingStub;
    private static final String NAME = "/remove_tags";
    private static final String DESCRIPTION = "Удалить определенные теги, прикрепленные к заданной ссылки";

    public RemoveTagsHandler(ContextRepository repository,
                          TagServiceGrpc.TagServiceBlockingStub tagServiceBlockingStub,
                          Validator linkValidator,
                          TagUtil tagUtil) {
        super(repository, linkValidator, NAME, DESCRIPTION, tagUtil.getTAGS_REQUEST());
        this.tagUtil = tagUtil;
        this.tagServiceBlockingStub = tagServiceBlockingStub;
    }

    @Override
    protected SendMessage handleWaitingTagsState(Update update) {
        long id = update.message().chat().id();
        String text = update.message().text();
        Set<String> tags = new HashSet<>();

        Arrays.stream(text.split(",")).forEach(tag -> tags.add(tag.trim()));

        if(tags.isEmpty()) {
            return new SendMessage(id, tagUtil.getTAGS_IS_EMPTY());
        }

        UserDomain userDomain = repository.getContext(id);
        try {
            TagsRemoveRequest removeRequest = TagsRemoveRequest.newBuilder()
                .setChatId(id)
                .setLink(userDomain.temporaryLink().toString())
                .addAllTags(tags.stream().toList())
                .build();

            LinkResponse linkResponse = tagServiceBlockingStub.removeTags(removeRequest);
            return tagUtil.processTags(linkResponse, id);
        } catch (StatusRuntimeException e) {
            return handleException(NAME, id, e);
        } finally {
            repository.reset(id);
        }
    }
}
