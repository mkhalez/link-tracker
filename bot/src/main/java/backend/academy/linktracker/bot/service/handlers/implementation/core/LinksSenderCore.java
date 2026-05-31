package backend.academy.linktracker.bot.service.handlers.implementation.core;

import backend.academy.linktracker.bot.infrastructure.dto.ValKeyLinkDto;
import backend.academy.linktracker.bot.properties.FaultToleranceProperties;
import backend.academy.linktracker.grpc.scrapper.AddLinkRequest;
import backend.academy.linktracker.grpc.scrapper.ChatIdRequest;
import backend.academy.linktracker.grpc.scrapper.LinkResponse;
import backend.academy.linktracker.grpc.scrapper.LinkServiceGrpc;
import backend.academy.linktracker.grpc.scrapper.RemoveLinkRequest;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.grpc.StatusRuntimeException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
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
public class LinksSenderCore {
    private final LinkServiceGrpc.LinkServiceBlockingStub linkServiceBlockingStub;
    private final FaultToleranceProperties faultToleranceProperties;

    public List<ValKeyLinkDto> getLinks(long id, String tag) {
        ChatIdRequest chatIdRequest = ChatIdRequest.newBuilder().setChatId(id).build();
        List<LinkResponse> links = linkServiceBlockingStub
                .withDeadlineAfter(faultToleranceProperties.getGrpcServicesTimeoutMs(), TimeUnit.MILLISECONDS)
                .getLinks(chatIdRequest)
                .getLinksList();

        return links.stream()
                .map(linkObject -> new ValKeyLinkDto(linkObject.getUrl(), new ArrayList<>(linkObject.getTagsList())))
                .collect(Collectors.toList());
    }

    public LinkResponse registerLink(AddLinkRequest addLinkRequest, long id) {
        return linkServiceBlockingStub
                .withDeadlineAfter(faultToleranceProperties.getGrpcServicesTimeoutMs(), TimeUnit.MILLISECONDS)
                .registerLink(addLinkRequest);
    }

    public LinkResponse removeLink(RemoveLinkRequest removeLinkRequest) {
        return linkServiceBlockingStub
                .withDeadlineAfter(faultToleranceProperties.getGrpcServicesTimeoutMs(), TimeUnit.MILLISECONDS)
                .removeLink(removeLinkRequest);
    }
}
