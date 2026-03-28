package backend.academy.linktracker.scrapper.infrastructure.globalexceptionhandlers;

import backend.academy.linktracker.scrapper.domain.exceptions.ScrapperControllerException;
import backend.academy.linktracker.scrapper.openapi.controller.model.ApiErrorResponse;
import java.util.Arrays;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
    private static final String TEXT_IS_NOT_LINK_OF_GITHUB_OR_STACKOVERFLOW =
            "Введенный текст не является ссылкой от github или stackoverflow";

    @ExceptionHandler
    public ResponseEntity<ApiErrorResponse> catchIncorrectRequestParametersException(ScrapperControllerException e) {
        String description = e.getDescription();
        HttpStatus status = e.getStatus();

        log.atError()
                .addKeyValue("exception name", e.getClass().getSimpleName())
                .addKeyValue("status", status)
                .log();
        e.printStackTrace();

        return new ResponseEntity<>(createApiErrorResponse(e, description, status.toString()), status);
    }

    @ExceptionHandler({
        MethodArgumentTypeMismatchException.class,
        HandlerMethodValidationException.class,
        MissingRequestHeaderException.class,
        MethodArgumentNotValidException.class
    })
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiErrorResponse catchIncorrectParameterException(Exception e) {
        HttpStatus status = HttpStatus.BAD_REQUEST;

        log.atError()
                .addKeyValue("exception name", e.getClass().getSimpleName())
                .addKeyValue("status", status)
                .log();
        e.printStackTrace();
        return createApiErrorResponse(e, TEXT_IS_NOT_LINK_OF_GITHUB_OR_STACKOVERFLOW, status.toString());
    }

    private List<String> getStackTrace(StackTraceElement[] stackTraceElements) {
        return Arrays.stream(stackTraceElements)
                .map(StackTraceElement::toString)
                .toList();
    }

    private ApiErrorResponse createApiErrorResponse(Exception e, String description, String statusCode) {
        return new ApiErrorResponse(
                description,
                statusCode,
                e.getClass().getSimpleName(),
                e.getMessage(),
                getStackTrace(e.getStackTrace()));
    }
}
