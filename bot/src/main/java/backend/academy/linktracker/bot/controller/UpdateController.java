package backend.academy.linktracker.bot.controller;

import backend.academy.linktracker.bot.controller.dto.LinkUpdate;
import com.pengrad.telegrambot.Callback;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.request.SendMessage;
import com.pengrad.telegrambot.response.SendResponse;
import jakarta.validation.Valid;
import java.io.IOException;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/updates")
@AllArgsConstructor
@Slf4j
public class UpdateController {
    private final TelegramBot bot;
    private static final String GETTING_SUCCESS_UPDATE = "Обновление обработано";

    @PostMapping
    public String getUpdate(@RequestBody @Valid LinkUpdate linkUpdate) {
        linkUpdate.tgChatIds().forEach(id -> sendMessage(id, linkUpdate.description()));

        log.atInfo().addKeyValue("url", linkUpdate.url()).log("received update from scrapper");
        return GETTING_SUCCESS_UPDATE;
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
            }
        });
    }
}
