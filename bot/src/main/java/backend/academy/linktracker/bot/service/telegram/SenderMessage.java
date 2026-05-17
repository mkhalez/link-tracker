package backend.academy.linktracker.bot.service.telegram;

import backend.academy.linktracker.bot.infrastructure.exception.TelegramSenderException;
import backend.academy.linktracker.grpc.scrapper.ApiErrorResponse;
import backend.academy.linktracker.grpc.scrapper.ChatIdRequest;
import backend.academy.linktracker.grpc.scrapper.ChatServiceGrpc;
import com.pengrad.telegrambot.Callback;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.TelegramException;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.model.request.ParseMode;
import com.pengrad.telegrambot.request.SendMessage;
import com.pengrad.telegrambot.response.BaseResponse;
import com.pengrad.telegrambot.response.SendResponse;
import io.grpc.Metadata;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import io.grpc.protobuf.ProtoUtils;
import java.io.IOException;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class SenderMessage {
    private final TelegramBot bot;
    private final ChatServiceGrpc.ChatServiceBlockingStub chatServiceBlockingStub;
    private static final int BOT_IS_BLOCKED_BY_USER_CODE = 403;
    private static final String SYNCHRONIZED_SENDER_ERROR_MESSAGE = "fail to send message to Telegram";

    public SenderMessage(TelegramBot bot, ChatServiceGrpc.ChatServiceBlockingStub chatServiceBlockingStub) {
        this.bot = bot;
        this.chatServiceBlockingStub = chatServiceBlockingStub;
    }

    public void synSend(long chatId, List<String> messages) {
        for(var messageForUser : messages) {
            SendMessage message = new SendMessage(chatId, messageForUser);
            message.setParseMode(ParseMode.HTML);

            SendResponse response = null;
            try{
                response = bot.execute(message);

                logTelegramRequestProcess(chatId, messageForUser, response);
            } catch (RuntimeException e) {
                log.atError().log("fail");
                throw new TelegramSenderException(SYNCHRONIZED_SENDER_ERROR_MESSAGE, e);
            }
        }
    }

    public void synSend(long chatId, String text) {
        SendMessage message = new SendMessage(chatId, text);
        message.setParseMode(ParseMode.HTML);

        SendResponse response = null;
        try{
            response = bot.execute(message);

            logTelegramRequestProcess(chatId, text, response);
        } catch (RuntimeException e) {
            log.atError().log("fail");
            throw new TelegramSenderException(SYNCHRONIZED_SENDER_ERROR_MESSAGE, e);
        }
    }

    public void send(Update update, SendMessage message) {
        long chatId = update.message().chat().id();
        String requestText = update.message().text();

        bot.execute(message, new Callback<SendMessage, SendResponse>() {
            @Override
            public void onResponse(SendMessage request, SendResponse response) {
                if (response.errorCode() == BOT_IS_BLOCKED_BY_USER_CODE) {
                    removeBlockedChat(chatId);
                    return;
                }

                logTelegramRequestProcess(chatId, requestText, response);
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

    public void send(long chatId, List<String> messages) {
        for(var messageForUser : messages) {
            SendMessage message = new SendMessage(chatId, messageForUser);
            message.setParseMode(ParseMode.HTML);

            bot.execute(message, new Callback<SendMessage, SendResponse>() {
                @Override
                public void onResponse(SendMessage request, SendResponse response) {
                    if (response.errorCode() == BOT_IS_BLOCKED_BY_USER_CODE) {
                        removeBlockedChat(chatId);
                        return;
                    }

                    logTelegramRequestProcess(chatId, messageForUser, response);
                }

                @Override
                public void onFailure(SendMessage request, IOException e) {
                    log.atError()
                        .addKeyValue("chat_id", chatId)
                        .addKeyValue("text to send", messageForUser)
                        .setCause(e)
                        .log("failed to send message to Telegram");
                }
            });
        }

    }

    public void send(long chatId, String text) {
        SendMessage message = new SendMessage(chatId, text);
        message.setParseMode(ParseMode.HTML);

        bot.execute(message, new Callback<SendMessage, SendResponse>() {
            @Override
            public void onResponse(SendMessage request, SendResponse response) {
                if (response.errorCode() == BOT_IS_BLOCKED_BY_USER_CODE) {
                    removeBlockedChat(chatId);
                    return;
                }

                logTelegramRequestProcess(chatId, text, response);
            }

            @Override
            public void onFailure(SendMessage request, IOException e) {
                log.atError()
                    .addKeyValue("chat_id", chatId)
                    .addKeyValue("text to send", text)
                    .setCause(e)
                    .log("failed to send message to Telegram");
            }
        });

    }

    private void logTelegramRequestProcess(long chatId, String text, SendResponse response) {
        log.atInfo()
            .addKeyValue("chat_id", chatId)
            .addKeyValue("text to send", text)
            .addKeyValue("telegram_ok", response.isOk())
            .addKeyValue("telegram_description", response.description())
            .log("telegram request processed successfully");
    }

    private void removeBlockedChat(long chatId) {
        ChatIdRequest chatIdRequest =
                ChatIdRequest.newBuilder().setChatId(chatId).build();
        try {
            chatServiceBlockingStub.removeChat(chatIdRequest);
            log.atInfo()
                    .addKeyValue("action", "remove blocked chat")
                    .addKeyValue("chat id", chatId)
                    .log();
        } catch (StatusRuntimeException e) {
            Metadata metadata = Status.trailersFromThrowable(e);
            ApiErrorResponse apiErrorResponse =
                    metadata.get(ProtoUtils.keyForProto(ApiErrorResponse.getDefaultInstance()));

            if(apiErrorResponse == null) {
                log.atError().log("fail to get apiErrorResponse from scrapper");
            } else {
                log.atError()
                    .addKeyValue("action", "remove chat")
                    .addKeyValue("description", apiErrorResponse.getDescription())
                    .addKeyValue("status code", apiErrorResponse.getCode())
                    .addKeyValue("exception name", apiErrorResponse.getExceptionName())
                    .addKeyValue("stacktrace", apiErrorResponse.getStacktraceList())
                    .setCause(e)
                    .log();
            }

        }
    }
}
