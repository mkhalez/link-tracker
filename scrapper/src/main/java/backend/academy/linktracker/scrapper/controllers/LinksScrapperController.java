package backend.academy.linktracker.scrapper.controllers;

import backend.academy.linktracker.scrapper.controllers.dto.AddLinkRequest;
import backend.academy.linktracker.scrapper.controllers.dto.LinkResponse;
import backend.academy.linktracker.scrapper.controllers.dto.ListLinksResponse;
import backend.academy.linktracker.scrapper.controllers.dto.RemoveLinkRequest;
import backend.academy.linktracker.scrapper.domain.exceptions.ScrapperControllerException;
import backend.academy.linktracker.scrapper.domain.models.LinkDomain;
import backend.academy.linktracker.scrapper.services.ILinkService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/links")
@AllArgsConstructor
@Slf4j
public class LinksScrapperController {
    private final ILinkService linkService;
    private final String OBJECT = this.getClass().getSimpleName();

    @PostMapping
    public LinkResponse addLink(
        @RequestHeader("Tg-Chat-Id") @Positive long id,
        @RequestBody @Valid AddLinkRequest addLinkRequest) {

        linkService.registerLink(id, addLinkRequest.link(), addLinkRequest.tags());
        log.atInfo()
            .addKeyValue("object", OBJECT)
            .addKeyValue("action", "add link")
            .log();
        return new LinkResponse(id, addLinkRequest.link(), addLinkRequest.tags());
    }

    @GetMapping
    public ListLinksResponse getLinks(
        @RequestHeader("Tg-Chat-Id") @Positive long id) {

        List<LinkResponse> linkResponses =  linkService.
            getLinks(id)
            .stream()
            .map(linkDomain ->
                new LinkResponse(id, linkDomain.getLink(), linkDomain.getTags()))
            .toList();

        log.atInfo()
            .addKeyValue("object", OBJECT)
            .addKeyValue("action", "get links")
            .log();
        return new ListLinksResponse(linkResponses, linkResponses.size());
    }

    @DeleteMapping
    public LinkResponse removeLink(
        @RequestHeader("Tg-Chat-Id") @Positive long id,
        @RequestBody @Valid RemoveLinkRequest removeLinkRequest) {

        LinkDomain linkDomain = linkService.removeLink(id, removeLinkRequest.uri());

        log.atInfo()
            .addKeyValue("object", OBJECT)
            .addKeyValue("action", "remove link")
            .log();

            return new LinkResponse(id, linkDomain.getLink(), linkDomain.getTags());
        }

}
