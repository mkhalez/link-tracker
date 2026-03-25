package backend.academy.linktracker.bot.service.handlers.interfaces;

import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;

public interface CommandHandler extends CommandMeta {
    SendMessage handle(Update update);
}
