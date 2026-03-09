package backend.academy.linktracker.scrapper.handlers;

import backend.academy.linktracker.scrapper.handlers.dto.AddLinkRequest;
import backend.academy.linktracker.scrapper.handlers.dto.ScrapperProperties;
import backend.academy.linktracker.scrapper.handlers.tools.ScrapperControllerException;
import backend.academy.linktracker.scrapper.repository.interfaces.IRepository;
import jakarta.validation.constraints.Positive;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("tg-chat")
@Slf4j
public class TgChatScrapperController {
    private final IRepository repository;
    private final ScrapperProperties scrapperProperties;

    public TgChatScrapperController(IRepository repository, ScrapperProperties scrapperProperties) {
        this.repository = repository;
        this.scrapperProperties = scrapperProperties;
    }

    @PostMapping(value = "/{id}", produces = "application/json")
    public ResponseEntity<?> registerChat(@PathVariable("id") @Positive long id) {
        String massage;

        if (repository.containsChat(id)) {
            String EXCEPTION_MESSAGE = "чат с id: " + id + " уже зарегистрирован";
            throw new ScrapperControllerException(EXCEPTION_MESSAGE,
                scrapperProperties.getChatExist(), HttpStatus.CONFLICT);
        }

        repository.registerChat(id);
        return ResponseEntity.ok().build();
    }
}
