package backend.academy.linktracker.bot.service.handlers.implementation.core;

import backend.academy.linktracker.bot.properties.FaultToleranceProperties;
import backend.academy.linktracker.grpc.scrapper.ChatIdRequest;
import backend.academy.linktracker.grpc.scrapper.ChatServiceGrpc;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.grpc.StatusRuntimeException;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
@Retryable(
        retryFor = StatusRuntimeException.class,
        maxAttemptsExpression = "${app.fault-tolerance.grpc-max-attempts}",
        exceptionExpression = """
                            #root.getStatus().getCode().toString() == 'DEADLINE_EXCEEDED' ||
                            #root.getStatus().getCode().toString() == 'UNAVAILABLE'
                            """,
        backoff =
                @Backoff(
                        delayExpression = "${app.fault-tolerance.grpc-delay}",
                        multiplierExpression = "${app.fault-tolerance.grpc-multiplier}"))
@CircuitBreaker(name = "CircuitBreakerService")
public class TechnicalSenderCore {
    private final ChatServiceGrpc.ChatServiceBlockingStub chatServiceBlockingStub;
    private final FaultToleranceProperties faultToleranceProperties;

    public void registerChat(ChatIdRequest chatIdRequest) {
        chatServiceBlockingStub
                .withDeadlineAfter(faultToleranceProperties.getGrpcServicesTimeoutMs(), TimeUnit.MILLISECONDS)
                .registerChat(chatIdRequest);
    }
}
