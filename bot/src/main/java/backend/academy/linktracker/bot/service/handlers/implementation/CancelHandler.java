package backend.academy.linktracker.bot.service.handlers.implementation;

import backend.academy.linktracker.bot.domain.repositories.ContextRepository;
import backend.academy.linktracker.bot.service.handlers.CommandHandler;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class CancelHandler implements CommandHandler {
    private final ContextRepository contextRepository;
    private static final String NAME = "/cancel";
    private static final String DESCRIPTION = "Отменить процесс добавления ссылки для отслеживания";
    private static final String RESPONSE = "Ваше состояние сброшено";

    public CancelHandler(@Qualifier("faultTolerantContextRepository") ContextRepository contextRepository) {
        this.contextRepository = contextRepository;
    }

    @Override
    public SendMessage handle(Update update) {
        long chatId = update.message().chat().id();
        contextRepository.reset(chatId);
        log.atInfo()
                .addKeyValue("command", NAME)
                .addKeyValue("response", RESPONSE)
                .log();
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
