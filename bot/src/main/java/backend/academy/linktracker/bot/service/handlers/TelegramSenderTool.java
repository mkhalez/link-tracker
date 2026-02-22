package backend.academy.linktracker.bot.service.handlers;

import com.pengrad.telegrambot.Callback;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import com.pengrad.telegrambot.response.SendResponse;
import java.io.IOException;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class TelegramSenderTool {
    public static void senMessage(Update update, TelegramBot bot, String response) {
        long chatId = update.message().chat().id();
        String requestText = update.message().text();
        SendMessage request = new SendMessage(chatId, response);

        bot.execute(request, new Callback<SendMessage, SendResponse>() {
            @Override
            public void onResponse(SendMessage request, SendResponse response) {
                log.atInfo()
                        .addKeyValue("chat_id", chatId)
                        .addKeyValue("request_text", requestText)
                        .addKeyValue("telegram_ok", response.isOk())
                        .addKeyValue("telegram_description", response.description())
                        .log("telegram request processed successfully");
            }

            @Override
            public void onFailure(SendMessage request, IOException e) {
                log.atError()
                        .addKeyValue("chat_id", chatId)
                        .addKeyValue("request_text", requestText)
                        .setCause(e)
                        .log("failed to send message to Telegram");
            }
        });
    }
}
