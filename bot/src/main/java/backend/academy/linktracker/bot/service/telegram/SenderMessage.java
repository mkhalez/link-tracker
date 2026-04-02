package backend.academy.linktracker.bot.service.telegram;

import backend.academy.linktracker.bot.openapi.client.api.ScrapperClientApi;
import backend.academy.linktracker.bot.openapi.client.model.ApiErrorResponse;
import com.pengrad.telegrambot.Callback;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import com.pengrad.telegrambot.response.SendResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import java.io.IOException;

@Component
@Slf4j
public class SenderMessage {
    private final TelegramBot bot;
    private final ScrapperClientApi scrapperClient;
    private final int BOT_IS_BLOCKED_BY_USER_CODE = 403;

    public SenderMessage(TelegramBot bot, ScrapperClientApi scrapperClient) {
        this.bot = bot;
        this.scrapperClient = scrapperClient;
    }

    public void send(Update update, SendMessage message) {
        long chatId = update.message().chat().id();
        String requestText = update.message().text();

        bot.execute(message, new Callback<SendMessage, SendResponse>() {
            @Override
            public void onResponse(SendMessage request, SendResponse response) {
                if(response.errorCode() == BOT_IS_BLOCKED_BY_USER_CODE) {
                    removeBlockedChat(chatId);
                    return;
                }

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
                e.printStackTrace();
            }
        });
    }

    public void send(long chatId, String text) {
        SendMessage message = new SendMessage(chatId, text);

        bot.execute(message, new Callback<SendMessage, SendResponse>() {
            @Override
            public void onResponse(SendMessage request, SendResponse response) {
                if(response.errorCode() == BOT_IS_BLOCKED_BY_USER_CODE) {
                    removeBlockedChat(chatId);
                    return;
                }

                log.atInfo()
                    .addKeyValue("chat_id", chatId)
                    .addKeyValue("text to send", text)
                    .addKeyValue("telegram_ok", response.isOk())
                    .addKeyValue("telegram_description", response.description())
                    .log("telegram request processed successfully");
            }

            @Override
            public void onFailure(SendMessage request, IOException e) {
                log.atError()
                    .addKeyValue("chat_id", chatId)
                    .addKeyValue("text to send", text)
                    .setCause(e)
                    .log("failed to send message to Telegram");
                e.printStackTrace();
            }
        });
    }

    private void removeBlockedChat(long chatId) {
        try {
            scrapperClient.removeChat(chatId);
            log.atInfo()
                .addKeyValue("action", "remove blocked chat")
                .addKeyValue("chat id", chatId)
                .log();
        } catch (HttpClientErrorException e) {
            ApiErrorResponse apiErrorResponse = e.getResponseBodyAs(ApiErrorResponse.class);
            log.atError()
                .addKeyValue("action", "remove chat")
                .addKeyValue("description", apiErrorResponse.getDescription())
                .addKeyValue("status code", apiErrorResponse.getCode())
                .addKeyValue("exception name", apiErrorResponse.getExceptionName())
                .addKeyValue("stacktrace", apiErrorResponse.getStacktrace())
                .log();

            e.printStackTrace();
        }
    }
}
