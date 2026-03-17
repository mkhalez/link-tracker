package backend.academy.linktracker.bot.service;

import backend.academy.linktracker.bot.service.handlers.interfaces.CommandHandler;
import com.pengrad.telegrambot.Callback;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.BotCommand;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import com.pengrad.telegrambot.request.SetMyCommands;
import com.pengrad.telegrambot.response.SendResponse;
import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class CommandDispatcher {
    private final Map<String, CommandHandler> handlers;
    private final TelegramBot bot;
    private final Environment environment;
    private static final String UNDEFINED_COMMAND =
            "Неизвестная команда. Воспользуйтесь /help, чтобы посмотреть список доступных команд.";

    public CommandDispatcher(List<CommandHandler> handlersList, TelegramBot bot, Environment environment) {
        this.handlers =
                handlersList.stream().collect(Collectors.toMap(CommandHandler::getCommand, Function.identity()));
        this.bot = bot;
        this.environment = environment;
    }

    public void processUpdate(Update update) {
        if (update.message() != null && update.message().text() != null) {
            String command = parseCommand(update.message().text());

            CommandHandler handler = handlers.get(command);

            if (handler != null) {
                SendMessage message = handler.handle(update);
                sendMessageToUser(update, message);
            } else {
                SendMessage notFoundHandlerMessage =
                        new SendMessage((long) update.message().chat().id(), UNDEFINED_COMMAND);
                sendMessageToUser(update, notFoundHandlerMessage);
            }
        }
    }

    private String parseCommand(String text) {
        return text.split(" ")[0];
    }

    @PostConstruct
    private void init() {
        if (Arrays.stream(environment.getActiveProfiles()).toList().contains("test")) {
            return;
        }
        BotCommand[] botCommands = handlers.values().stream()
                .map(handler -> new BotCommand(handler.getCommand(), handler.getDescription()))
                .toList()
                .toArray(new BotCommand[0]);

        SetMyCommands setMyCommands = new SetMyCommands(botCommands);
        bot.execute(setMyCommands);
    }

    private void sendMessageToUser(Update update, SendMessage message) {
        long chatId = update.message().chat().id();
        String requestText = update.message().text();

        bot.execute(message, new Callback<SendMessage, SendResponse>() {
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
