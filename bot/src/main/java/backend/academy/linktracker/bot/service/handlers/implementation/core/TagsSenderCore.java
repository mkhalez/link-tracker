package backend.academy.linktracker.bot.service.handlers.implementation.core;

import backend.academy.linktracker.bot.properties.FaultToleranceProperties;
import backend.academy.linktracker.grpc.scrapper.LinkResponse;
import backend.academy.linktracker.grpc.scrapper.TagServiceGrpc;
import backend.academy.linktracker.grpc.scrapper.TagsAddRequest;
import backend.academy.linktracker.grpc.scrapper.TagsGetRequest;
import backend.academy.linktracker.grpc.scrapper.TagsRemoveRequest;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.grpc.StatusRuntimeException;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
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
public class TagsSenderCore {
    private final TagServiceGrpc.TagServiceBlockingStub tagServiceBlockingStub;
    private final FaultToleranceProperties faultToleranceProperties;

    public LinkResponse addTags(TagsAddRequest addRequest) {
        return tagServiceBlockingStub
                .withDeadlineAfter(faultToleranceProperties.getGrpcServicesTimeoutMs(), TimeUnit.MILLISECONDS)
                .addTags(addRequest);
    }

    public LinkResponse removeTags(TagsRemoveRequest removeRequest) {
        return tagServiceBlockingStub
                .withDeadlineAfter(faultToleranceProperties.getGrpcServicesTimeoutMs(), TimeUnit.MILLISECONDS)
                .removeTags(removeRequest);
    }

    public LinkResponse getTags(TagsGetRequest tagsGetRequest) {
        return tagServiceBlockingStub
                .withDeadlineAfter(faultToleranceProperties.getGrpcServicesTimeoutMs(), TimeUnit.MILLISECONDS)
                .getTags(tagsGetRequest);
    }
}
