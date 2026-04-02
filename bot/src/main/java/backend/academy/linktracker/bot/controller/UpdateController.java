package backend.academy.linktracker.bot.controller;

import backend.academy.linktracker.bot.openapi.controller.api.ControllerApi;
import backend.academy.linktracker.bot.openapi.controller.model.LinkUpdate;
import backend.academy.linktracker.bot.service.telegram.SenderMessage;
import com.pengrad.telegrambot.Callback;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.request.SendMessage;
import com.pengrad.telegrambot.response.SendResponse;
import java.io.IOException;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@AllArgsConstructor
@Slf4j
public class UpdateController implements ControllerApi {
    private final TelegramBot bot;
    private final SenderMessage senderMessage;

    @Override
    public ResponseEntity<Void> getUpdate(LinkUpdate linkUpdate) {
        linkUpdate.getTgChatIds().forEach(id -> senderMessage.send(id, linkUpdate.getDescription()));

        log.atInfo().addKeyValue("url", linkUpdate.getUrl()).log("received update from scrapper");
        return ResponseEntity.ok().build();
    }
}
