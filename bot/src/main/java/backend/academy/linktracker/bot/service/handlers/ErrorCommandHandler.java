package backend.academy.linktracker.bot.service.handlers;

import backend.academy.linktracker.bot.service.handlers.interfaces.InternalHandler;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.Update;
import jakarta.validation.constraints.NotEmpty;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "app.handlers.error")
@RequiredArgsConstructor
@Validated
public class ErrorCommandHandler implements InternalHandler {
    @Autowired
    private TelegramBot bot;

    @NotEmpty
    private final String response;

    @Override
    public void handle(Update update) {
        TelegramSenderTool.senMessage(update, bot, response);
    }
}
