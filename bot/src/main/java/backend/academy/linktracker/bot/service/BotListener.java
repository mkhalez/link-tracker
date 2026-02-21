package backend.academy.linktracker.bot.service;

import com.pengrad.telegrambot.Callback;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.request.BaseRequest;
import com.pengrad.telegrambot.request.SendMessage;
import com.pengrad.telegrambot.response.BaseResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.io.IOException;

@Service
public class BotListener {
    @Autowired
    private TelegramBot bot;
    @Autowired
    private UpdateHandler updateHandler;

    public void run() {
        bot.setUpdatesListener(
                updates -> {
                    for (var update : updates) {
                        updateHandler.processUpdate(update);
                    }
                    return UpdatesListener.CONFIRMED_UPDATES_ALL;
                }, e -> {
                    if (e.response() != null) {
                        e.response().errorCode();
                        e.response().description();
                    } else {
                        e.printStackTrace();
                    }
                });
    }
}
