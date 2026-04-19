package backend.academy.linktracker.bot.service.handlers;

import backend.academy.linktracker.grpc.bot.ApiErrorResponse;
import com.pengrad.telegrambot.request.SendMessage;
import io.grpc.Metadata;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import io.grpc.protobuf.ProtoUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.client.HttpClientErrorException;

@Slf4j
public abstract class AbstractCommandHandler implements CommandHandler {
    protected SendMessage handleException(String commandName, long id, StatusRuntimeException e) {
        Metadata metadata = Status.trailersFromThrowable(e);
        ApiErrorResponse apiErrorResponse = metadata.get(ProtoUtils.keyForProto(ApiErrorResponse.getDefaultInstance()));
        log.atError()
                .addKeyValue("command", commandName)
                .addKeyValue("description", apiErrorResponse.getDescription())
                .addKeyValue("status code", apiErrorResponse.getCode())
                .addKeyValue("exception name", apiErrorResponse.getExceptionName())
                .addKeyValue("stacktrace", apiErrorResponse.getStacktraceList())
                .log();

        e.printStackTrace();

        return new SendMessage(id, apiErrorResponse.getDescription());
    }
}
