package backend.academy.linktracker.bot.service.handlers.implementation;

import backend.academy.linktracker.bot.properties.FaultToleranceProperties;
import backend.academy.linktracker.bot.service.handlers.AbstractCommandHandler;
import backend.academy.linktracker.bot.service.handlers.implementation.core.TechnicalSenderCore;
import backend.academy.linktracker.grpc.scrapper.ChatIdRequest;
import backend.academy.linktracker.grpc.scrapper.ChatServiceGrpc;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.grpc.StatusRuntimeException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
@RequiredArgsConstructor
public class StartHandler extends AbstractCommandHandler {
    private final TechnicalSenderCore technicalSenderCore;
    private final FaultToleranceProperties faultToleranceProperties;
    private static final String NAME = "/start";
    private static final String DESCRIPTION = "Начать работу с ботом";
    private static final String RESPONSE = "Добро пожаловать! Используйте /help, чтобы посмотреть доступные команды.";

    @Override
    public SendMessage handle(Update update) {
        long id = update.message().chat().id();
        ChatIdRequest chatIdRequest = ChatIdRequest.newBuilder().setChatId(id).build();
        try {
            technicalSenderCore.registerChat(chatIdRequest);

            log.atInfo()
                    .addKeyValue("chat_id", id)
                    .addKeyValue("command", NAME)
                    .addKeyValue("response", RESPONSE)
                    .log();

            return new SendMessage(id, RESPONSE);
        } catch (StatusRuntimeException e) {
            return handleException(NAME, id, e);
        } catch (CallNotPermittedException e) {
            return handleCallNotPermittedException(NAME, id, e);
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
