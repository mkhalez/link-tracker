package backend.academy.linktracker.bot.service.handlers.interfaces;

import com.pengrad.telegrambot.model.Update;

public interface CommandHandler extends CommandMeta {
    void handle(Update update);
}
