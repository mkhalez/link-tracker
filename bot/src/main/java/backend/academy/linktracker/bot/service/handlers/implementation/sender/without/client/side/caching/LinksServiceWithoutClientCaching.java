package backend.academy.linktracker.bot.service.handlers.implementation.sender.without.client.side.caching;

import backend.academy.linktracker.bot.infrastructure.dto.ValKeyLinkDto;
import backend.academy.linktracker.bot.service.handlers.implementation.sender.LinksClientService;
import backend.academy.linktracker.bot.service.handlers.implementation.sender.core.LinksSenderCore;
import backend.academy.linktracker.grpc.scrapper.AddLinkRequest;
import backend.academy.linktracker.grpc.scrapper.LinkResponse;
import backend.academy.linktracker.grpc.scrapper.RemoveLinkRequest;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;

@RequiredArgsConstructor
public class LinksServiceWithoutClientCaching implements LinksClientService {
    private final LinksSenderCore linksSenderService;

    @Override
    @Cacheable(value = "list_of_links", key = "#id")
    public List<ValKeyLinkDto> getLinks(long id, String tag) {
        return linksSenderService.getLinks(id, tag);
    }

    @Override
    @CacheEvict(value = "list_of_links", key = "#id")
    public LinkResponse registerLink(AddLinkRequest addLinkRequest, long id) {
        return linksSenderService.registerLink(addLinkRequest, id);
    }

    @Override
    @CacheEvict(value = "list_of_links", key = "#id")
    public LinkResponse removeLink(RemoveLinkRequest removeLinkRequest, long id) {
        return linksSenderService.removeLink(removeLinkRequest);
    }
}
