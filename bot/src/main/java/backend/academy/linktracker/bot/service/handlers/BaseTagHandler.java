package backend.academy.linktracker.bot.service.handlers;

import backend.academy.linktracker.bot.domain.models.UserDomain;
import backend.academy.linktracker.bot.domain.repositories.ContextRepository;
import backend.academy.linktracker.bot.service.handlers.implementation.sender.TagsClientService;
import backend.academy.linktracker.bot.service.validation.Validator;
import backend.academy.linktracker.grpc.scrapper.LinkResponse;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.grpc.StatusRuntimeException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.beans.factory.annotation.Qualifier;

public abstract class BaseTagHandler extends AbstractCommandHandlerWithState {
    private final String name;

    public BaseTagHandler(
            @Qualifier("faultTolerantContextRepository") ContextRepository repository,
            TagsClientService tagsClientService,
            Validator linkValidator,
            TagUtil tagUtil,
            String name,
            String description) {
        super(repository, linkValidator, name, description, tagUtil.getTAGS_REQUEST(), tagUtil, tagsClientService);
        this.name = name;
    }

    protected abstract LinkResponse grpcRequest(long id, String link, List<String> tags);

    @Override
    protected SendMessage handleWaitingTagsState(Update update) {
        long id = update.message().chat().id();
        String text = update.message().text();
        Set<String> tags = new HashSet<>();

        Arrays.stream(text.split(",")).forEach(tag -> tags.add(tag.trim()));

        if (tags.isEmpty()) {
            return new SendMessage(id, tagUtil.getTAGS_IS_EMPTY());
        }

        UserDomain userDomain = repository.getContext(id);
        try {
            LinkResponse linkResponse = grpcRequest(
                    id, userDomain.temporaryLink().toString(), tags.stream().toList());
            return tagUtil.processTags(linkResponse, id);
        } catch (StatusRuntimeException e) {
            return handleException(name, id, e);
        } catch (CallNotPermittedException e) {
            return handleCallNotPermittedException(name, id, e);
        } finally {
            repository.reset(id);
        }
    }
}
