package backend.academy.linktracker.bot.service.handlers.implementation.sender.without.client.side.caching;

import backend.academy.linktracker.bot.service.handlers.implementation.sender.TagsClientService;
import backend.academy.linktracker.bot.service.handlers.implementation.sender.core.TagsSenderCore;
import backend.academy.linktracker.grpc.scrapper.LinkResponse;
import backend.academy.linktracker.grpc.scrapper.TagsAddRequest;
import backend.academy.linktracker.grpc.scrapper.TagsRemoveRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;

@RequiredArgsConstructor
public class TagsServiceWithoutClientCaching implements TagsClientService {
    private final TagsSenderCore tagsSenderService;

    @CacheEvict(value = "list_of_links", key = "#id")
    @Override
    public LinkResponse addTags(TagsAddRequest addRequest, long id) {
        return tagsSenderService.addTags(addRequest);
    }

    @CacheEvict(value = "list_of_links", key = "#id")
    @Override
    public LinkResponse removeTags(TagsRemoveRequest removeRequest, long id) {
        return tagsSenderService.removeTags(removeRequest);
    }
}
