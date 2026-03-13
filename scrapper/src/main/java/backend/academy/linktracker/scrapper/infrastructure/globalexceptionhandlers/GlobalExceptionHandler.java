package backend.academy.linktracker.scrapper.infrastructure.globalexceptionhandlers;

import backend.academy.linktracker.scrapper.controllers.dto.ApiErrorResponse;
import backend.academy.linktracker.scrapper.domain.exceptions.ScrapperControllerException;
import backend.academy.linktracker.scrapper.properties.ScrapperProperties;
import java.util.Arrays;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
@AllArgsConstructor
@Slf4j
public class GlobalExceptionHandler {
    private ScrapperProperties scrapperProperties;

    @ExceptionHandler
    public ResponseEntity<ApiErrorResponse> catchIncorrectRequestParametersException(ScrapperControllerException e) {
        String description = e.getDescription();
        HttpStatus status = e.getStatus();

        log.atError()
                .addKeyValue("exception name", e.getClass().getSimpleName())
                .addKeyValue("status", status)
                .log();

        return new ResponseEntity<>(createApiErrorResponse(e, description, status.toString()), status);
    }

    @ExceptionHandler({
        MethodArgumentTypeMismatchException.class,
        HandlerMethodValidationException.class,
        MissingRequestHeaderException.class
    })
    public ResponseEntity<ApiErrorResponse> catchIncorrectParameterException(Exception e) {
        String description = scrapperProperties.getIncorrectResponseParameter();
        HttpStatus status = HttpStatus.BAD_REQUEST;

        log.atError()
                .addKeyValue("exception name", e.getClass().getSimpleName())
                .addKeyValue("status", status)
                .log();

        return new ResponseEntity<>(createApiErrorResponse(e, description, status.toString()), status);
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
