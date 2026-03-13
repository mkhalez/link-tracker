package backend.academy.linktracker.bot.service.handlers.implementation;

import backend.academy.linktracker.bot.client.ScrapperClient;
import backend.academy.linktracker.bot.client.dto.ApiErrorResponse;
import backend.academy.linktracker.bot.service.handlers.CommandHandler;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;

@Service
@Slf4j
<<<<<<< HEAD
public class StartHandler implements CommandHandler{
=======
@AllArgsConstructor
public class StartHandler implements CommandHandler {
    private final TelegramBot bot;
    private final CommandConfig startConfig;
>>>>>>> 3563f94 (ИСправлены замечания линтера, регулярное выржение более простое, public модификатор в интерфейсе, серия для моего исключения, дефолт вариант в switch case)
    private final ScrapperClient scrapperClient;
    private static final String NAME = "/start";
    private static final String DESCRIPTION = "Начать работу с ботом";
    private static final String RESPONSE = "Добро пожаловать! Используйте /help, чтобы посмотреть доступные команды.";

    public StartHandler(ScrapperClient scrapperClient) {
        this.scrapperClient = scrapperClient;
    }

    @Override
<<<<<<< HEAD
    public SendMessage handle(Update update) {
        long id  = update.message().chat().id();
=======
    public void handle(Update update) {
        long id = update.message().chat().id();
>>>>>>> 3563f94 (ИСправлены замечания линтера, регулярное выржение более простое, public модификатор в интерфейсе, серия для моего исключения, дефолт вариант в switch case)
        try {
            scrapperClient.registerChat(update.message().chat().id());

            log.atInfo()
<<<<<<< HEAD
                .addKeyValue("chat_id", id)
                .addKeyValue("command", NAME)
                .addKeyValue("response", RESPONSE)
                .log();

            return new SendMessage(id, RESPONSE);
=======
                    .addKeyValue("chat_id", id)
                    .addKeyValue("command", startConfig.name())
                    .addKeyValue("response", startConfig.response())
                    .log();
>>>>>>> 3563f94 (ИСправлены замечания линтера, регулярное выржение более простое, public модификатор в интерфейсе, серия для моего исключения, дефолт вариант в switch case)

        } catch (HttpClientErrorException e) {
            ApiErrorResponse apiErrorResponse = e.getResponseBodyAs(ApiErrorResponse.class);

            log.atError()
<<<<<<< HEAD
                .addKeyValue("command", NAME)
                .addKeyValue("description", apiErrorResponse.description())
                .addKeyValue("status code", apiErrorResponse.code())
                .addKeyValue("exception name", apiErrorResponse.exceptionName())
                .addKeyValue("stacktrace", apiErrorResponse.stacktrace())
                .log();
            return new SendMessage(id, apiErrorResponse.description());
=======
                    .addKeyValue("command", startConfig.name())
                    .addKeyValue("description", apiErrorResponse.description())
                    .addKeyValue("status code", apiErrorResponse.code())
                    .addKeyValue("exception name", apiErrorResponse.exceptionName())
                    .addKeyValue("stacktrace", apiErrorResponse.stacktrace())
                    .log();
>>>>>>> 3563f94 (ИСправлены замечания линтера, регулярное выржение более простое, public модификатор в интерфейсе, серия для моего исключения, дефолт вариант в switch case)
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
