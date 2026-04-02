package backend.academy.linktracker.scrapper.controllers;

import backend.academy.linktracker.scrapper.domain.models.LinkDomain;
import backend.academy.linktracker.scrapper.openapi.controller.api.LinksScrapperControllerApi;
import backend.academy.linktracker.scrapper.openapi.controller.model.AddLinkRequest;
import backend.academy.linktracker.scrapper.openapi.controller.model.LinkResponse;
import backend.academy.linktracker.scrapper.openapi.controller.model.ListLinksResponse;
import backend.academy.linktracker.scrapper.openapi.controller.model.RemoveLinkRequest;
import backend.academy.linktracker.scrapper.services.LinkService;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@AllArgsConstructor
@Slf4j
public class LinksScrapperController implements LinksScrapperControllerApi {
    private final LinkService linkService;

    @Override
    public ResponseEntity<LinkResponse> addLink(Long tgChatId, AddLinkRequest addLinkRequest) {
        linkService.registerLink(tgChatId, addLinkRequest.getLink(), addLinkRequest.getTags());
        log.atInfo().addKeyValue("action", "add link").log();
        return new ResponseEntity<>(
                new LinkResponse(tgChatId, addLinkRequest.getLink(), addLinkRequest.getTags()), HttpStatus.OK);
    }

    @Override
    public ResponseEntity<ListLinksResponse> getLinks(Long tgChatId) {
        List<LinkResponse> linkResponses = linkService.getLinksOfChat(tgChatId).stream()
                .map(linkDomain -> new LinkResponse(tgChatId, linkDomain.getLink(), linkDomain.getTags()))
                .toList();

        log.atInfo().addKeyValue("action", "get links").log();
        return new ResponseEntity<>(new ListLinksResponse(linkResponses, linkResponses.size()), HttpStatus.OK);
    }

    @Override
    public ResponseEntity<LinkResponse> removeLink(Long tgChatId, RemoveLinkRequest removeLinkRequest) {
        LinkDomain linkDomain = linkService.removeLink(tgChatId, removeLinkRequest.getLink());

        log.atInfo().addKeyValue("action", "remove link").log();

        return new ResponseEntity<>(
                new LinkResponse(tgChatId, linkDomain.getLink(), linkDomain.getTags()), HttpStatus.OK);
    }
}
