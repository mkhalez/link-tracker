package backend.academy.linktracker.bot.service.handlers.implementation.sender;

import backend.academy.linktracker.bot.infrastructure.dto.ValKeyLinkDto;
import backend.academy.linktracker.grpc.scrapper.AddLinkRequest;
import backend.academy.linktracker.grpc.scrapper.LinkResponse;
import backend.academy.linktracker.grpc.scrapper.RemoveLinkRequest;
import java.util.List;

public interface LinksClientService {
    List<ValKeyLinkDto> getLinks(long id, String tag);

    LinkResponse registerLink(AddLinkRequest addLinkRequest, long id);

    LinkResponse removeLink(RemoveLinkRequest removeLinkRequest, long id);
}
