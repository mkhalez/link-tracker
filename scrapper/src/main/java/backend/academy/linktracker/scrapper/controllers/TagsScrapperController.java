package backend.academy.linktracker.scrapper.controllers;

import backend.academy.linktracker.grpc.scrapper.LinkResponse;
import backend.academy.linktracker.grpc.scrapper.TagServiceGrpc;
import backend.academy.linktracker.grpc.scrapper.TagsAddRequest;
import backend.academy.linktracker.grpc.scrapper.TagsGetRequest;
import backend.academy.linktracker.grpc.scrapper.TagsRemoveRequest;
import backend.academy.linktracker.scrapper.domain.models.LinkDomain;
import backend.academy.linktracker.scrapper.services.TagService;
import io.grpc.stub.StreamObserver;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.grpc.server.service.GrpcService;
import java.net.URI;

@Slf4j
@GrpcService
@AllArgsConstructor
public class TagsScrapperController extends TagServiceGrpc.TagServiceImplBase {
    private final TagService tagService;

    @Override
    public void getTags(TagsGetRequest request, StreamObserver<LinkResponse> responseObserver) {
       LinkDomain linkDomain = tagService.getTags(request.getChatId(), URI.create(request.getLink()));
       log.atInfo().addKeyValue("action", "get tags")
           .addKeyValue("source", "controller")
           .log();

       LinkResponse linkResponse = LinkResponse.newBuilder()
           .setId(linkDomain.getId())
               .setUrl(linkDomain.getLink().toString())
                   .addAllTags(linkDomain.getTags())
                       .build();

       responseObserver.onNext(linkResponse);
       responseObserver.onCompleted();
    }

    @Override
    public void removeTags(TagsRemoveRequest request, StreamObserver<LinkResponse> responseObserver) {
        LinkDomain linkDomain = tagService.removeTags(request.getChatId(), URI.create(request.getLink()), request.getTagsList());
        log.atInfo().addKeyValue("action", "get tags")
            .addKeyValue("source", "controller")
            .log();

        LinkResponse linkResponse = LinkResponse.newBuilder()
            .setId(linkDomain.getId())
            .setUrl(linkDomain.getLink().toString())
            .addAllTags(linkDomain.getTags())
            .build();

        responseObserver.onNext(linkResponse);
        responseObserver.onCompleted();
    }

    @Override
    public void addTags(TagsAddRequest request, StreamObserver<LinkResponse> responseObserver) {
        LinkDomain linkDomain = tagService.addTags(request.getChatId(), URI.create(request.getLink()), request.getTagsList());
        log.atInfo().addKeyValue("action", "get tags")
            .addKeyValue("source", "controller")
            .log();

        LinkResponse linkResponse = LinkResponse.newBuilder()
            .setId(linkDomain.getId())
            .setUrl(linkDomain.getLink().toString())
            .addAllTags(linkDomain.getTags())
            .build();

        responseObserver.onNext(linkResponse);
        responseObserver.onCompleted();
    }
}
