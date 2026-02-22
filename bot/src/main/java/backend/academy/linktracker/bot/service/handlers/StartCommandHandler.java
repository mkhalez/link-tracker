package backend.academy.linktracker.bot.service.handlers;

import backend.academy.linktracker.bot.service.handlers.interfaces.CommandHandler;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.Update;
import jakarta.validation.constraints.NotEmpty;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@RequiredArgsConstructor
@ConfigurationProperties(prefix = "app.handlers.start")
@Validated
public class StartCommandHandler implements CommandHandler {
    @NotEmpty
    private final String name;

    @NotEmpty
    private final String description;

    @NotEmpty
    private final String response;

    @Autowired
    private TelegramBot bot;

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
}
