package backend.academy.linktracker.bot.service.handlers.implementation.sender;

import backend.academy.linktracker.grpc.scrapper.ChatIdRequest;
import backend.academy.linktracker.grpc.scrapper.LinkResponse;
import backend.academy.linktracker.grpc.scrapper.LinkServiceGrpc;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GetLinksService {
    private final LinkServiceGrpc.LinkServiceBlockingStub linkServiceBlockingStub;

    @Cacheable(value = "list_of_links", key = "#id")
    public String getLinks(long id, String tag) {
        ChatIdRequest chatIdRequest = ChatIdRequest.newBuilder().setChatId(id).build();
        List<LinkResponse> links =
            linkServiceBlockingStub.getLinks(chatIdRequest).getLinksList();

        return links.stream()
            .filter(linkObject ->
                tag == null || linkObject.getTagsList().contains(tag))
            .filter(Objects::nonNull)
            .map(LinkResponse::getUrl)
            .collect(Collectors.joining("\n"));
    }
}
