package backend.academy.linktracker.scrapper.controllers;

import backend.academy.linktracker.scrapper.services.IChatService;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("tg-chat")
@AllArgsConstructor
@Slf4j
public class TgChatScrapperController {
    private final IChatService chatService;
    private final String OBJECT = this.getClass().getSimpleName();

    @PostMapping(value = "/{id}")
    public void registerChat(@PathVariable("id") @Positive long id) {
        chatService.registerChat(id);
        log.atInfo()
            .addKeyValue("object", OBJECT)
            .addKeyValue("action", "register chat")
            .log();
    }

    @DeleteMapping(value = "/{id}")
    public void removeChat(@PathVariable("id") @Positive long id) {
        chatService.removeChat(id);
        log.atInfo()
            .addKeyValue("object", OBJECT)
            .addKeyValue("action", "remove chat")
            .log();
    }
}
