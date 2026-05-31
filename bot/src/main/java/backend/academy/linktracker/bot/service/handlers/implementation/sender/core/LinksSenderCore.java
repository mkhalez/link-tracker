package backend.academy.linktracker.bot.service.handlers.implementation.sender.core;

import backend.academy.linktracker.bot.infrastructure.dto.ValKeyLinkDto;
import backend.academy.linktracker.grpc.scrapper.AddLinkRequest;
import backend.academy.linktracker.grpc.scrapper.ChatIdRequest;
import backend.academy.linktracker.grpc.scrapper.LinkResponse;
import backend.academy.linktracker.grpc.scrapper.LinkServiceGrpc;
import backend.academy.linktracker.grpc.scrapper.RemoveLinkRequest;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class LinksSenderCore {
    private final LinkServiceGrpc.LinkServiceBlockingStub linkServiceBlockingStub;

    public List<ValKeyLinkDto> getLinks(long id, String tag) {
        ChatIdRequest chatIdRequest = ChatIdRequest.newBuilder().setChatId(id).build();
        List<LinkResponse> links =
                linkServiceBlockingStub.getLinks(chatIdRequest).getLinksList();

        return links.stream()
                .map(linkObject -> new ValKeyLinkDto(linkObject.getUrl(), new ArrayList<>(linkObject.getTagsList())))
                .collect(Collectors.toList());
    }

    public LinkResponse registerLink(AddLinkRequest addLinkRequest, long id) {
        return linkServiceBlockingStub.registerLink(addLinkRequest);
    }

    public LinkResponse removeLink(RemoveLinkRequest removeLinkRequest) {
        return linkServiceBlockingStub.removeLink(removeLinkRequest);
    }
}
