package backend.academy.linktracker.bot.dispatcher;

import backend.academy.linktracker.bot.domain.models.UserDomain;
import backend.academy.linktracker.bot.domain.models.UserState;
import backend.academy.linktracker.bot.domain.repositories.ContextRepository;
import backend.academy.linktracker.bot.ratelimiter.RateLimiter;
import backend.academy.linktracker.bot.service.handlers.CommandHandler;
import backend.academy.linktracker.bot.service.telegram.SenderMessage;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.BotCommand;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import com.pengrad.telegrambot.request.SetMyCommands;
import jakarta.annotation.PostConstruct;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class CommandDispatcher {
    private final Map<String, CommandHandler> handlers;
    private final TelegramBot bot;
    private final Environment environment;
    private final ContextRepository repository;
    private final SenderMessage senderMessage;
    private final RateLimiter rateLimiter;
    private static final String UNDEFINED_COMMAND =
            "Неизвестная команда. Воспользуйтесь /help, чтобы посмотреть список доступных команд.";
    private static final String UNDEFINED_TEXT = "Воспользуйтесь /help, чтобы посмотреть список доступных команд.";
    private static final String BIG_NUMBER_OF_REQUEST =
            "Превышен лимит запросов, подождите некоторое время перед следующей отправкой";

    public CommandDispatcher(
            List<CommandHandler> handlersList,
            TelegramBot bot,
            Environment environment,
            @Qualifier("faultTolerantContextRepository") ContextRepository repository,
            SenderMessage senderMessage,
            RateLimiter rateLimiter) {
        this.handlers =
                handlersList.stream().collect(Collectors.toMap(CommandHandler::getCommand, Function.identity()));
        this.bot = bot;
        this.environment = environment;
        this.repository = repository;
        this.senderMessage = senderMessage;
        this.rateLimiter = rateLimiter;
    }

    public void processUpdate(Update update) {
        if (update.message() != null && update.message().text() != null) {
            String command = parseCommand(update.message().text());
            long chatId = update.message().chat().id();

            if (!rateLimiter.hasAccess(chatId)) {
                SendMessage bigNumberOfRequestMessage =
                        new SendMessage((long) update.message().chat().id(), BIG_NUMBER_OF_REQUEST);
                senderMessage.send(update, bigNumberOfRequestMessage);
                return;
            }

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
                senderMessage.send(update, notFoundHandlerMessage);
                return;
            }
            SendMessage notFoundHandlerMessage =
                    new SendMessage((long) update.message().chat().id(), UNDEFINED_TEXT);
            senderMessage.send(update, notFoundHandlerMessage);
        }
    }

    private void invoke(String command, Update update) {
        CommandHandler handler = handlers.get(command);
        if (handler != null) {
            SendMessage message = handler.handle(update);
            senderMessage.send(update, message);
        }
    }

    private String parseCommand(String text) {
        return text.split(" ")[0].toLowerCase();
    }

    @PostConstruct
    private void init() {
        try {
            if (Arrays.stream(environment.getActiveProfiles()).toList().contains("test")) {
                return;
            }
            BotCommand[] botCommands = handlers.values().stream()
                    .map(handler -> new BotCommand(handler.getCommand(), handler.getDescription()))
                    .toList()
                    .toArray(new BotCommand[0]);

            SetMyCommands setMyCommands = new SetMyCommands(botCommands);
            bot.execute(setMyCommands);
        } catch (RuntimeException e) {
            log.atError().setCause(e).log();
        }
    }
}
