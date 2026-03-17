package backend.academy.linktracker.bot.service.handlers;

import backend.academy.linktracker.bot.service.handlers.interfaces.CommandHandler;
import backend.academy.linktracker.bot.service.handlers.interfaces.CommandMeta;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class HelpCommandHandler implements CommandHandler {
    private static final String NAME = "/help";
    private static final String DESCRIPTION = "Получать список доступных команд";
    private String response = "Cписок доступных команд";

    public HelpCommandHandler(List<CommandMeta> commandMetasList) {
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
