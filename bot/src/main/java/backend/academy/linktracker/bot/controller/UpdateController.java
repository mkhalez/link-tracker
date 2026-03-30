package backend.academy.linktracker.bot.controller;

import backend.academy.linktracker.bot.openapi.controller.api.ControllerApi;
import backend.academy.linktracker.bot.openapi.controller.model.LinkUpdate;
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

    @Override
    public ResponseEntity<Void> getUpdate(LinkUpdate linkUpdate) {
        linkUpdate.getTgChatIds().forEach(id -> sendMessage(id, linkUpdate.getDescription()));

        log.atInfo().addKeyValue("url", linkUpdate.getUrl()).log("received update from scrapper");
        return ResponseEntity.ok().build();
    }

    private void sendMessage(long chatId, String text) {
        SendMessage message = new SendMessage(chatId, text);

        bot.execute(message, new Callback<SendMessage, SendResponse>() {
            @Override
            public void onResponse(SendMessage request, SendResponse response) {
                log.atInfo()
                        .addKeyValue("chat_id", chatId)
                        .addKeyValue("message", text)
                        .addKeyValue("telegram_ok", response.isOk())
                        .addKeyValue("telegram_description", response.description())
                        .log("telegram request processed successfully");
            }

            @Override
            public void onFailure(SendMessage request, IOException e) {
                log.atError()
                        .addKeyValue("chat_id", chatId)
                        .addKeyValue("request_text", text)
                        .addKeyValue("telegram_description", request.getText())
                        .setCause(e)
                        .log("failed to send message to Telegram");
                e.printStackTrace();
            }
        });
    }
}
