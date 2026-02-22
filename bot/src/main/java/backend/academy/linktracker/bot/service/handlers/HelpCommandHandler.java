package backend.academy.linktracker.bot.service.handlers;

import backend.academy.linktracker.bot.service.handlers.interfaces.CommandHandler;
import backend.academy.linktracker.bot.service.handlers.interfaces.CommandMeta;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.Update;
import jakarta.annotation.PostConstruct;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@RequiredArgsConstructor
@Validated
@ConfigurationProperties(prefix = "app.handlers.help")
public class HelpCommandHandler implements CommandHandler {
    @NotEmpty
    private final String name;

    @NotEmpty
    private final String description;

    @NotEmpty
    private final String responseFromFile;

    @Autowired
    private TelegramBot bot;

    private String response;

    @Autowired
    private List<CommandMeta> commandMetasList;

    @Override
    public void handle(Update update) {
        TelegramSenderTool.senMessage(update, bot, response);
    }

    @Override
    public String getCommand() {
        return name;
    }

    @Override
    public String getDescription() {
        return description;
    }

    @PostConstruct
    void createListOfCommands() {
        StringBuilder stringBuilder = new StringBuilder(responseFromFile);
        stringBuilder.append(":\n");

        for (var commandMeta : commandMetasList) {
            stringBuilder
                    .append(commandMeta.getDescription())
                    .append(": ")
                    .append(commandMeta.getCommand())
                    .append("\n");
        }

        stringBuilder.append(description).append(": ").append(name);

        response = stringBuilder.toString();
    }
}
