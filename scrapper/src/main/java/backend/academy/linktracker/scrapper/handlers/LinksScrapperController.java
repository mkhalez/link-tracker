package backend.academy.linktracker.scrapper.handlers;

import backend.academy.linktracker.scrapper.handlers.dto.AddLinkRequest;
import backend.academy.linktracker.scrapper.handlers.dto.LinkResponse;
import backend.academy.linktracker.scrapper.handlers.dto.ScrapperProperties;
import backend.academy.linktracker.scrapper.handlers.tools.ScrapperControllerException;
import backend.academy.linktracker.scrapper.repository.dto.LinkDomain;
import backend.academy.linktracker.scrapper.repository.interfaces.IRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/links")
@Slf4j
public class LinksScrapperController {
    private final IRepository repository;
    private final ScrapperProperties scrapperProperties;

    public LinksScrapperController(IRepository repository, ScrapperProperties scrapperProperties) {
        this.repository = repository;
        this.scrapperProperties = scrapperProperties;
    }

    @PostMapping(produces = "application/json")
    public ResponseEntity<?> addLink(
        @RequestHeader("Tg-Chat-Id") @Positive long id,
        @RequestBody @Valid AddLinkRequest addLinkRequest) {

        if(!repository.containsChat(id)) {
            String EXCEPTION_MESSAGE = "чат с id: " + id + " не зарегистрирован";

            throw new ScrapperControllerException(EXCEPTION_MESSAGE,
                scrapperProperties.getChatNotExist(), HttpStatus.NOT_FOUND);
        }

        if(repository.containsLink(id, addLinkRequest.link().toString())) {
            String EXCEPTION_MESSAGE = "ссылка: " + addLinkRequest.link() + "в чате: " + id + "уже отслеживается";

            throw new ScrapperControllerException(EXCEPTION_MESSAGE,
                scrapperProperties.getLinkBeingTrack(), HttpStatus.CONFLICT);
        }

        repository.addLink(id, new LinkDomain(addLinkRequest.link().toString(), addLinkRequest.tags()));
        return ResponseEntity.ok().body(new LinkResponse(id, addLinkRequest.link(), addLinkRequest.tags()));
    }
}
