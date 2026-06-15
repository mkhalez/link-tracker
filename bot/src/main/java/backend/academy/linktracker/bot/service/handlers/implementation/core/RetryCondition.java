package backend.academy.linktracker.bot.service.handlers.implementation.core;

import backend.academy.linktracker.bot.properties.FaultToleranceProperties;
import io.grpc.StatusRuntimeException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RetryCondition {
    private final FaultToleranceProperties properties;

    public boolean shouldRetry(StatusRuntimeException e) {
        return properties
                .getRetryableExceptionCodes()
                .contains(e.getStatus().getCode().toString());
    }
}
