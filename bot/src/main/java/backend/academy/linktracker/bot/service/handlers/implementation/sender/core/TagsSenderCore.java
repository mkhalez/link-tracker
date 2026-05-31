package backend.academy.linktracker.bot.service.handlers.implementation.sender.core;

import backend.academy.linktracker.grpc.scrapper.LinkResponse;
import backend.academy.linktracker.grpc.scrapper.TagServiceGrpc;
import backend.academy.linktracker.grpc.scrapper.TagsAddRequest;
import backend.academy.linktracker.grpc.scrapper.TagsRemoveRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TagsSenderCore {
    private final TagServiceGrpc.TagServiceBlockingStub tagServiceBlockingStub;

    public LinkResponse addTags(TagsAddRequest addRequest) {
        return tagServiceBlockingStub.addTags(addRequest);
    }

    public LinkResponse removeTags(TagsRemoveRequest removeRequest) {
        return tagServiceBlockingStub.removeTags(removeRequest);
    }
}
