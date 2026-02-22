package backend.academy.linktracker.bot.service.handlers;

import com.pengrad.telegrambot.model.Update;

public interface InternalHandler {
    void handle(Update update);
}
