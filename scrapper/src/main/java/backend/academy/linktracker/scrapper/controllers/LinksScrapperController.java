package backend.academy.linktracker.scrapper.controllers;

import backend.academy.linktracker.grpc.scrapper.AddLinkRequest;
import backend.academy.linktracker.grpc.scrapper.ChatIdRequest;
import backend.academy.linktracker.grpc.scrapper.LinkResponse;
import backend.academy.linktracker.grpc.scrapper.LinkServiceGrpc;
import backend.academy.linktracker.grpc.scrapper.ListLinksResponse;
import backend.academy.linktracker.grpc.scrapper.RemoveLinkRequest;
import backend.academy.linktracker.scrapper.domain.models.LinkDomain;
import backend.academy.linktracker.scrapper.services.LinkService;
import java.net.URI;
import java.util.List;
import io.grpc.stub.StreamObserver;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.grpc.server.service.GrpcService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@Slf4j
@GrpcService
@AllArgsConstructor
public class LinksScrapperController extends LinkServiceGrpc.LinkServiceImplBase {
    private final LinkService linkService;

    @Override
    public void getLinks(ChatIdRequest request, StreamObserver<ListLinksResponse> responseObserver) {
        long tgChatId = request.getChatId();
        List<LinkResponse> linkResponses = linkService.getLinksOfChat(tgChatId).stream()
            .map(linkDomain -> LinkResponse.newBuilder()
                .setId(tgChatId)
                .setUrl(linkDomain.getLink().toString())
                .addAllTags(linkDomain.getTags())
                .build())
            .toList();

        log.atInfo().addKeyValue("action", "get links").log();
        ListLinksResponse listLinksResponse = ListLinksResponse.newBuilder()
            .addAllLinks(linkResponses)
            .setSize(linkResponses.size())
            .build();

        responseObserver.onNext(listLinksResponse);
        responseObserver.onCompleted();
    }

    @Override
    public void registerLink(AddLinkRequest request, StreamObserver<LinkResponse> responseObserver) {
        long tgChatId = request.getChatId();
        String link = request.getLink();

        linkService.registerLink(tgChatId, URI.create(link), request.getTagsList());
        log.atInfo().addKeyValue("action", "add link").log();

        LinkResponse linkResponse = LinkResponse.newBuilder()
            .setId(tgChatId)
            .setUrl(link)
            .addAllTags(request.getTagsList())
            .build();

        responseObserver.onNext(linkResponse);
        responseObserver.onCompleted();
    }

    @Override
    public void removeLink(RemoveLinkRequest request, StreamObserver<LinkResponse> responseObserver) {
        long tgChatId = request.getChatId();
        String link = request.getLink();

        LinkDomain linkDomain = linkService.removeLink(tgChatId, URI.create(link));

        log.atInfo().addKeyValue("action", "remove link").log();

        LinkResponse linkResponse = LinkResponse.newBuilder()
            .setId(linkDomain.getId())
            .setUrl(linkDomain.getLink().toString())
            .addAllTags(linkDomain.getTags())
            .build();

        responseObserver.onNext(linkResponse);
        responseObserver.onCompleted();
    }

}
