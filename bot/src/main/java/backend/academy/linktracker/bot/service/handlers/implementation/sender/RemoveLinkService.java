package backend.academy.linktracker.bot.service.handlers.implementation.sender;

import backend.academy.linktracker.grpc.scrapper.LinkResponse;
import backend.academy.linktracker.grpc.scrapper.LinkServiceGrpc;
import backend.academy.linktracker.grpc.scrapper.RemoveLinkRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RemoveLinkService {
    private final LinkServiceGrpc.LinkServiceBlockingStub linkServiceBlockingStub;

    @CacheEvict(value = "list_of_links", key = "#id")
    public LinkResponse removeLink(RemoveLinkRequest removeLinkRequest) {
        return linkServiceBlockingStub.removeLink(removeLinkRequest);
    }
}
