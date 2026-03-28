package backend.academy.linktracker.bot.service.handlers.implementation;

import backend.academy.linktracker.bot.openapi.client.api.ScrapperClientApi;
import backend.academy.linktracker.bot.service.handlers.AbstractCommandHandler;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;

@Service
@Slf4j
public class StartHandler extends AbstractCommandHandler {
    private final ScrapperClientApi scrapperClient;
    private static final String NAME = "/start";
    private static final String DESCRIPTION = "Начать работу с ботом";
    private static final String RESPONSE = "Добро пожаловать! Используйте /help, чтобы посмотреть доступные команды.";

    public StartHandler(ScrapperClientApi scrapperClient) {
        this.scrapperClient = scrapperClient;
    }

    @Override
    public SendMessage handle(Update update) {
        long id = update.message().chat().id();
        try {
            scrapperClient.tgChatIdPost(update.message().chat().id());

            log.atInfo()
                    .addKeyValue("chat_id", id)
                    .addKeyValue("command", NAME)
                    .addKeyValue("response", RESPONSE)
                    .log();

            return new SendMessage(id, RESPONSE);
        } catch (HttpClientErrorException e) {
            return handleException(NAME, id, e);
        }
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
