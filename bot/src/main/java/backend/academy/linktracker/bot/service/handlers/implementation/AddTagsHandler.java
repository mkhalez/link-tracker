package backend.academy.linktracker.bot.service.handlers.implementation;

import backend.academy.linktracker.bot.domain.repositories.ContextRepository;
import backend.academy.linktracker.bot.service.handlers.BaseTagHandler;
import backend.academy.linktracker.bot.service.handlers.TagUtil;
import backend.academy.linktracker.bot.service.handlers.implementation.sender.TagsClientService;
import backend.academy.linktracker.bot.service.validation.Validator;
import backend.academy.linktracker.grpc.scrapper.LinkResponse;
import backend.academy.linktracker.grpc.scrapper.TagsAddRequest;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class AddTagsHandler extends BaseTagHandler {
    private static final String NAME = "/add_tags";
    private static final String DESCRIPTION = "Добавить к отслеживаемой ссылке новые теги";

    public AddTagsHandler(
            @Qualifier("faultTolerantContextRepository") ContextRepository repository,
            TagsClientService tagsClientService,
            Validator linkValidator,
            TagUtil tagUtil) {
        super(repository, tagsClientService, linkValidator, tagUtil, NAME, DESCRIPTION);
    }

    @Override
    protected LinkResponse grpcRequest(long id, String link, List<String> tags) {
        TagsAddRequest addRequest = TagsAddRequest.newBuilder()
                .setChatId(id)
                .setLink(link)
                .addAllTags(tags)
                .build();

        return tagsClientService.addTags(addRequest, id);
    }
}
