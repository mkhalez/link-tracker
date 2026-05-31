package backend.academy.linktracker.bot.service.handlers.implementation.sender.core;

import backend.academy.linktracker.bot.properties.FaultToleranceProperties;
import backend.academy.linktracker.grpc.scrapper.LinkResponse;
import backend.academy.linktracker.grpc.scrapper.TagServiceGrpc;
import backend.academy.linktracker.grpc.scrapper.TagsAddRequest;
import backend.academy.linktracker.grpc.scrapper.TagsRemoveRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.concurrent.TimeUnit;

@Service
public class TagsSenderCore {
    private final TagServiceGrpc.TagServiceBlockingStub tagServiceBlockingStubWithDeadline;

    public TagsSenderCore(TagServiceGrpc.TagServiceBlockingStub tagServiceBlockingStub,
                          FaultToleranceProperties faultToleranceProperties) {
        this.tagServiceBlockingStubWithDeadline = tagServiceBlockingStub.withDeadlineAfter(faultToleranceProperties.getGrpcServicesTimeoutMs(), TimeUnit.MILLISECONDS);
    }

    public LinkResponse addTags(TagsAddRequest addRequest) {
        return tagServiceBlockingStubWithDeadline.addTags(addRequest);
    }

    public LinkResponse removeTags(TagsRemoveRequest removeRequest) {
        return tagServiceBlockingStubWithDeadline.removeTags(removeRequest);
    }
}
