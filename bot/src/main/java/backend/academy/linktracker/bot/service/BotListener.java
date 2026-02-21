package backend.academy.linktracker.bot.service;

import com.pengrad.telegrambot.Callback;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.request.BaseRequest;
import com.pengrad.telegrambot.request.SendMessage;
import com.pengrad.telegrambot.response.BaseResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.io.IOException;

@Service
@Slf4j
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
                        log.atError()
                            .addKeyValue("error_code", e.response().errorCode())
                            .addKeyValue("description", e.response().description())
                            .log("telegram API error during updates listening");
                    } else {
                        log.atError().setCause(e).log("unknown error in updates listener");
                    }
                });
    }
}
