package backend.academy.linktracker.bot.service.handlers.implementation;

import backend.academy.linktracker.bot.service.handlers.CommandHandler;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class CancelHandler implements CommandHandler {
    private static final String NAME = "/cancel";
    private static final String DESCRIPTION = "Отменить процесс добавления ссылки для отслеживания";
    private static final String RESPONSE = "Больше нет ссылок на этапе добавления к отслеживаемым";

    @Override
    public SendMessage handle(Update update) {
        long chatId = update.message().chat().id();
        return new SendMessage(chatId, RESPONSE);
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
