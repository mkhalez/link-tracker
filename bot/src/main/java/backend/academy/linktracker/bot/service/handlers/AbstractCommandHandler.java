package backend.academy.linktracker.bot.service.handlers;

import backend.academy.linktracker.grpc.scrapper.ApiErrorResponse;
import com.pengrad.telegrambot.request.SendMessage;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.grpc.Metadata;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import io.grpc.protobuf.ProtoUtils;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public abstract class AbstractCommandHandler implements CommandHandler {
    private static final String SERVICE_TEMPORARILY_NOT_RESPONDING = "сервис временно не отвечает";

    protected SendMessage handleException(String commandName, long id, StatusRuntimeException e) {
        Metadata metadata = Status.trailersFromThrowable(e);
        ApiErrorResponse apiErrorResponse = metadata.get(ProtoUtils.keyForProto(ApiErrorResponse.getDefaultInstance()));
        if (apiErrorResponse == null) {
            log.atError().log("fail to get response from scrapper");
            return new SendMessage(id, SERVICE_TEMPORARILY_NOT_RESPONDING);
        } else {
            log.atError()
                    .addKeyValue("command", commandName)
                    .addKeyValue("description", apiErrorResponse.getDescription())
                    .addKeyValue("status code", apiErrorResponse.getCode())
                    .addKeyValue("exception name", apiErrorResponse.getExceptionName())
                    .addKeyValue("stacktrace", apiErrorResponse.getStacktraceList())
                    .setCause(e)
                    .log();
            return new SendMessage(id, apiErrorResponse.getDescription());
        }
    }

    protected SendMessage handleCallNotPermittedException(String commandName, long id, CallNotPermittedException e) {
        log.atError()
                .addKeyValue("command", commandName)
                .addKeyValue("event", "fail to send request to scrapper, circuit breaker works")
                .setCause(e)
                .log();
        return new SendMessage(id, SERVICE_TEMPORARILY_NOT_RESPONDING);
    }
}
