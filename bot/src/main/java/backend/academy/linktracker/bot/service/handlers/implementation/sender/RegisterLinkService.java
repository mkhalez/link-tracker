package backend.academy.linktracker.bot.service.handlers.implementation.sender;

import backend.academy.linktracker.grpc.scrapper.AddLinkRequest;
import backend.academy.linktracker.grpc.scrapper.LinkResponse;
import backend.academy.linktracker.grpc.scrapper.LinkServiceGrpc;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RegisterLinkService {
    private final LinkServiceGrpc.LinkServiceBlockingStub linkServiceBlockingStub;

    @CacheEvict(value = "list_of_links", key = "#id")
    public LinkResponse registerLink(AddLinkRequest addLinkRequest, long id) {
        return linkServiceBlockingStub.registerLink(addLinkRequest);
    }
}
