package backend.academy.linktracker.bot.dispatcher;

import backend.academy.linktracker.bot.domain.models.UserDomain;
import backend.academy.linktracker.bot.domain.models.UserState;
import backend.academy.linktracker.bot.domain.repositories.ContextRepository;
import backend.academy.linktracker.bot.service.handlers.CommandHandler;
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
    private final ContextRepository repository;
    private static final String UNDEFINED_COMMAND =
            "Неизвестная команда. Воспользуйтесь /help, чтобы посмотреть список доступных команд.";
    private static final String UNDEFINED_TEXT = "Воспользуйтесь /help, чтобы посмотреть список доступных команд.";

    public CommandDispatcher(
            List<CommandHandler> handlersList, TelegramBot bot, Environment environment, ContextRepository repository) {
        this.handlers =
                handlersList.stream().collect(Collectors.toMap(CommandHandler::getCommand, Function.identity()));
        this.bot = bot;
        this.environment = environment;
        this.repository = repository;
    }

    public void processUpdate(Update update) {
        if (update.message() != null && update.message().text() != null) {
            String command = parseCommand(update.message().text());
            long chatId = update.message().chat().id();
            UserDomain context = repository.getContext(chatId);
            UserState state = context.state();
            boolean isCommand = handlers.containsKey(command);

            if (!isCommand && state != UserState.DEFAULT) {
                String usedCommand = context.initiatorCommand();
                log.atInfo()
                        .addKeyValue("text", update.message().text())
                        .addKeyValue("command", usedCommand)
                        .log("process text");

                invoke(usedCommand, update);
                return;
            }

            if (isCommand) {
                log.atInfo().addKeyValue("command", command).log("process command");
                repository.reset(chatId);
                invoke(command, update);
                return;
            }

            if (command.startsWith("/")) {
                log.atInfo().log("process unknown command");
                repository.reset(chatId);
                SendMessage notFoundHandlerMessage =
                        new SendMessage((long) update.message().chat().id(), UNDEFINED_COMMAND);
                sendMessageToUser(update, notFoundHandlerMessage);
                return;
            }
            SendMessage notFoundHandlerMessage =
                    new SendMessage((long) update.message().chat().id(), UNDEFINED_TEXT);
            sendMessageToUser(update, notFoundHandlerMessage);
        }
    }

    private void invoke(String command, Update update) {
        CommandHandler handler = handlers.get(command);
        if (handler != null) {
            SendMessage message = handler.handle(update);
            sendMessageToUser(update, message);
        }
    }

    private String parseCommand(String text) {
        return text.split(" ")[0].toLowerCase();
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
                e.printStackTrace();
            }
        });
    }
}
