package backend.academy.linktracker.bot.service.telegram;

import backend.academy.linktracker.bot.dispatcher.CommandDispatcher;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@AllArgsConstructor
public class BotListener {
    private final TelegramBot bot;
    private final CommandDispatcher dispatcher;

    public void run() {
        bot.setUpdatesListener(
                updates -> {
                    for (var update : updates) {
                        dispatcher.processUpdate(update);
                    }
                    return UpdatesListener.CONFIRMED_UPDATES_ALL;
                },
                e -> {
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
