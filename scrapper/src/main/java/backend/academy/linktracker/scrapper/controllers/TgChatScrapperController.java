package backend.academy.linktracker.scrapper.controllers;

import backend.academy.linktracker.scrapper.openapi.controller.api.TgChatScrapperControllerApi;
import backend.academy.linktracker.scrapper.services.ChatService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@AllArgsConstructor
@Slf4j
public class TgChatScrapperController implements TgChatScrapperControllerApi {
    private final ChatService chatService;

    @Override
    public ResponseEntity<Void> removeChat(Long id) {
        chatService.removeChat(id);
        log.atInfo().addKeyValue("action", "remove chat").log();
        return ResponseEntity.ok().build();
    }

    @Override
    public ResponseEntity<Void> registerChat(Long id) {
        chatService.registerChat(id);
        log.atInfo().addKeyValue("action", "register chat").log();
        return ResponseEntity.ok().build();
    }
}
