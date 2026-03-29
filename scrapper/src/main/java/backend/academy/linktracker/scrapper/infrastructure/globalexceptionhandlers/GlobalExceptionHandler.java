package backend.academy.linktracker.scrapper.infrastructure.globalexceptionhandlers;

import backend.academy.linktracker.scrapper.domain.exceptions.ScrapperControllerException;
import backend.academy.linktracker.scrapper.openapi.controller.model.ApiErrorResponse;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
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
    private static final String INCORRECT_ADD_LINK_RESPONSE_PARAMETER = "Некорректные параметры запроса";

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
    })
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiErrorResponse catchIncorrectParameterException(Exception e) {
        HttpStatus status = HttpStatus.BAD_REQUEST;

        log.atError()
                .addKeyValue("exception name", e.getClass().getSimpleName())
                .addKeyValue("status", status)
                .log();
        e.printStackTrace();
        return createApiErrorResponse(e, INCORRECT_ADD_LINK_RESPONSE_PARAMETER, status.toString());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiErrorResponse catchIncorrectLinkException(MethodArgumentNotValidException e) {
        String errorMessage = e.getBindingResult().getFieldErrors().stream()
            .map(FieldError::getDefaultMessage)
            .findFirst()
            .orElse(INCORRECT_ADD_LINK_RESPONSE_PARAMETER);
        HttpStatus status = HttpStatus.BAD_REQUEST;

        log.atError()
            .addKeyValue("exception name", e.getClass().getSimpleName())
            .addKeyValue("status", status)
            .log();
        e.printStackTrace();
        return createApiErrorResponse(e, errorMessage, status.toString());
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
