package backend.academy.linktracker.scrapper.infrastructure.globalexceptionhandlers;

import backend.academy.linktracker.grpc.scrapper.ApiErrorResponse;
import backend.academy.linktracker.scrapper.domain.exceptions.ScrapperControllerException;
import io.grpc.Metadata;
import io.grpc.Status;
import io.grpc.StatusException;
import io.grpc.protobuf.ProtoUtils;
import java.util.Arrays;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.grpc.server.exception.GrpcExceptionHandler;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class GlobalExceptionHandler implements GrpcExceptionHandler {
    private static final String INCORRECT_ADD_LINK_RESPONSE_PARAMETER = "Некорректные параметры запроса";

    @Override
    public @Nullable StatusException handleException(Throwable exception) {
        if (exception instanceof ScrapperControllerException) {
            ScrapperControllerException scrapperControllerException = (ScrapperControllerException) exception;
            String description = scrapperControllerException.getDescription();
            HttpStatus status = scrapperControllerException.getStatus();

            log.atError()
                    .addKeyValue(
                            "exception name",
                            scrapperControllerException.getClass().getSimpleName())
                    .addKeyValue("status", status)
                    .log();
            scrapperControllerException.printStackTrace();

            Metadata.Key<ApiErrorResponse> apiErrorResponseKey =
                    ProtoUtils.keyForProto(ApiErrorResponse.getDefaultInstance());
            ApiErrorResponse apiErrorResponse =
                    createApiErrorResponse(scrapperControllerException, description, status.toString());
            Metadata metadata = new Metadata();
            metadata.put(apiErrorResponseKey, apiErrorResponse);

            return getStatus(status).asException(metadata);
        } else {
            HttpStatus status = HttpStatus.BAD_REQUEST;
            Metadata.Key<ApiErrorResponse> apiErrorResponseKey =
                    ProtoUtils.keyForProto(ApiErrorResponse.getDefaultInstance());
            Exception cause =
                    (exception instanceof Exception) ? (Exception) exception : new RuntimeException(exception);
            ApiErrorResponse apiErrorResponse =
                    createApiErrorResponse(cause, INCORRECT_ADD_LINK_RESPONSE_PARAMETER, status.toString());

            Metadata metadata = new Metadata();
            metadata.put(apiErrorResponseKey, apiErrorResponse);

            return getStatus(status).asException(metadata);
        }
    }

    private ApiErrorResponse createApiErrorResponse(Exception e, String description, String statusCode) {
        return ApiErrorResponse.newBuilder()
                .setDescription(description)
                .setCode(statusCode)
                .setExceptionName(e.getClass().getSimpleName())
                .setExceptionMessage(e.getMessage())
                .addAllStacktrace(Arrays.stream(e.getStackTrace())
                        .map(StackTraceElement::toString)
                        .toList())
                .build();
    }

    private Status getStatus(HttpStatus status) {
        return switch (status) {
            case NOT_FOUND -> Status.NOT_FOUND;
            case BAD_REQUEST -> Status.INVALID_ARGUMENT;
            case CONFLICT -> Status.ALREADY_EXISTS;
            case FORBIDDEN -> Status.PERMISSION_DENIED;
            case UNAUTHORIZED -> Status.UNAUTHENTICATED;
            case SERVICE_UNAVAILABLE -> Status.UNAVAILABLE;
            default -> Status.INTERNAL;
        };
    }
}
