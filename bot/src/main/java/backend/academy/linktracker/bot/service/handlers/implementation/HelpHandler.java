package backend.academy.linktracker.bot.service.handlers.implementation;

import backend.academy.linktracker.bot.service.handlers.CommandHandler;
import backend.academy.linktracker.bot.service.handlers.CommandMeta;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import java.util.List;
import org.springframework.stereotype.Service;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class HelpHandler implements CommandHandler {
    private static final String NAME = "/help";
    private static final String DESCRIPTION = "Получать список доступных команд";
    private String response = "Cписок доступных команд";

    public HelpHandler(List<CommandMeta> commandMetasList) {
        StringBuilder stringBuilder = new StringBuilder(response);

        stringBuilder.append(":\n");

        for (var commandMeta : commandMetasList) {
            stringBuilder
                    .append(commandMeta.getDescription())
                    .append(": ")
                    .append(commandMeta.getCommand())
                    .append("\n");
        }

        stringBuilder.append(DESCRIPTION).append(": ").append(NAME);
        response = stringBuilder.toString();
    }

    @Override
    public SendMessage handle(Update update) {
        long chatId = update.message().chat().id();
        log.atInfo()
            .addKeyValue("command", NAME)
            .log();
        return new SendMessage(chatId, response);
    }

    @Override
    public String getCommand() {
        return NAME;
    }

    @Override
    public String getDescription() {
        return DESCRIPTION;
    }
}
