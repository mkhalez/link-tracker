package backend.academy.linktracker.bot.service.handlers;

import backend.academy.linktracker.bot.openapi.client.model.ApiErrorResponse;
import com.pengrad.telegrambot.request.SendMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.client.HttpClientErrorException;

@Slf4j
public abstract class AbstractCommandHandler implements CommandHandler {
    protected SendMessage handleException(String commandName, long id, HttpClientErrorException e) {
        ApiErrorResponse apiErrorResponse = e.getResponseBodyAs(ApiErrorResponse.class);
        log.atError()
                .addKeyValue("command", commandName)
                .addKeyValue("description", apiErrorResponse.getDescription())
                .addKeyValue("status code", apiErrorResponse.getCode())
                .addKeyValue("exception name", apiErrorResponse.getExceptionName())
                .addKeyValue("stacktrace", apiErrorResponse.getStacktrace())
                .log();

        e.printStackTrace();

        return new SendMessage(id, apiErrorResponse.getDescription());
    }

    protected SendMessage handleException(
            String commandName, long id, HttpClientErrorException e, String errorMessage) {
        ApiErrorResponse apiErrorResponse = e.getResponseBodyAs(ApiErrorResponse.class);
        log.atError()
                .addKeyValue("command", commandName)
                .addKeyValue("description", apiErrorResponse.getDescription())
                .addKeyValue("status code", apiErrorResponse.getCode())
                .addKeyValue("exception name", apiErrorResponse.getExceptionName())
                .addKeyValue("stacktrace", apiErrorResponse.getStacktrace())
                .log();

        e.printStackTrace();

        return new SendMessage(id, errorMessage);
    }
}
