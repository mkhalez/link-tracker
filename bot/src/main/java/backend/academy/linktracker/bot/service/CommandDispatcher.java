package backend.academy.linktracker.bot.service;

import backend.academy.linktracker.bot.service.handlers.interfaces.CommandHandler;
import backend.academy.linktracker.bot.service.handlers.interfaces.InternalHandler;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.BotCommand;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SetMyCommands;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class CommandDispatcher {
    private final Map<String, CommandHandler> handlers;
    @Autowired
    private InternalHandler errorHandler;
    @Autowired
    private TelegramBot bot;
    @Autowired
    private Environment environment;

    @Autowired
    public CommandDispatcher(List<CommandHandler> handlersList) {
        this.handlers = handlersList.stream()
            .collect(Collectors.toMap(
                CommandHandler::getCommand, Function.identity()));
    }

    public void processUpdate(Update update) {
        if (update.message() != null) {
            String command = parseCommand(update.message().text());
            dispatch(command, update);
        }
    }

    private void dispatch(String command, Update update) {
        CommandHandler handler = handlers.get(command);

        if(handler != null) {
            handler.handle(update);
            return;
        }
        errorHandler.handle(update);
    }

    private String parseCommand(String text) {
        return text.split(" ")[0];
    }


    @PostConstruct
    private void init() {
        if(Arrays.stream(environment.getActiveProfiles()).toList().contains("test")) {
            return;
        }
        BotCommand[] botCommands = handlers.values().stream()
            .map(handler -> new BotCommand(handler.getCommand(), handler.getDescription()))
            .toList().toArray(new BotCommand[0]);

        SetMyCommands setMyCommands = new SetMyCommands(botCommands);
        bot.execute(setMyCommands);
    }
}
