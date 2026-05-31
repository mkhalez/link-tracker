package backend.academy.linktracker.bot.service.handlers.implementation;

import backend.academy.linktracker.bot.properties.FaultToleranceProperties;
import backend.academy.linktracker.bot.service.handlers.AbstractCommandHandler;
import backend.academy.linktracker.bot.service.handlers.TagUtil;
import backend.academy.linktracker.bot.service.handlers.implementation.core.TagsSenderCore;
import backend.academy.linktracker.bot.service.validation.Validator;
import backend.academy.linktracker.grpc.scrapper.LinkResponse;
import backend.academy.linktracker.grpc.scrapper.TagServiceGrpc;
import backend.academy.linktracker.grpc.scrapper.TagsGetRequest;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.grpc.StatusRuntimeException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.time.Duration;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
@RequiredArgsConstructor
public class GetTagsHandler extends AbstractCommandHandler {
    private final TagsSenderCore tagsSenderCore;
    private final TagUtil tagUtil;
    private final Validator linkValidator;
    private static final String NAME = "/tags";
    private static final String DESCRIPTION =
            "Список тегов определенной ссылки, в качестве второго параметра нужно передать ссылку";
    private static final int TWO_OBJECT_IN_MESSAGE_LINK_AND_COMMAND = 2;
    private static final int INDEX_OF_LINK = 1;
    protected static final String TEXT_IS_NOT_LINK_OF_GITHUB_OR_STACKOVERFLOW =
            "Введенный текст не является ссылкой, ведущей на github или stackoverflow";


    @Override
    public SendMessage handle(Update update) {
        long id = update.message().chat().id();
        String[] object = update.message().text().split(" ");
        String link = object.length == TWO_OBJECT_IN_MESSAGE_LINK_AND_COMMAND ? object[INDEX_OF_LINK] : null;
        if (link == null || !linkValidator.validate(link)) {
            log.atError()
                    .addKeyValue("chat id", id)
                    .addKeyValue("text", link)
                    .addKeyValue("description", TEXT_IS_NOT_LINK_OF_GITHUB_OR_STACKOVERFLOW)
                    .log();

            return new SendMessage(id, TEXT_IS_NOT_LINK_OF_GITHUB_OR_STACKOVERFLOW);
        }

        try {
            TagsGetRequest tagsGetRequest =
                    TagsGetRequest.newBuilder().setChatId(id).setLink(link).build();

            LinkResponse linkResponse = tagsSenderCore.getTags(tagsGetRequest);

            return tagUtil.processTags(linkResponse, id);
        } catch (CallNotPermittedException e) {
            return handleCallNotPermittedException(NAME, id, e);
        } catch (StatusRuntimeException e) {
            return handleException(NAME, id, e);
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
