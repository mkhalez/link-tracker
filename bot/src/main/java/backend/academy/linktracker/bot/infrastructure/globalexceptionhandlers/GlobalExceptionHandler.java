package backend.academy.linktracker.bot.infrastructure.globalexceptionhandlers;

import backend.academy.linktracker.bot.client.dto.ApiErrorResponse;import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import java.util.Arrays;
import java.util.List;

@RestControllerAdvice
@AllArgsConstructor
public class GlobalExceptionHandler {
    private static final String GETTING_FAIL_UPDATE = "Некорректные параметры запроса";

    @ExceptionHandler({
        MethodArgumentTypeMismatchException.class,
        HandlerMethodValidationException.class,
        MissingRequestHeaderException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiErrorResponse catchIncorrectParameterException(Exception e) {
        return createApiErrorResponse(e, GETTING_FAIL_UPDATE, HttpStatus.BAD_REQUEST.toString());
    }

    private ApiErrorResponse createApiErrorResponse(Exception e, String description, String statusCode) {
        return new ApiErrorResponse(
            description,
            statusCode,
            e.getClass().getSimpleName(),
            e.getMessage(),
            getStackTrace(e.getStackTrace()));
    }

    private List<String> getStackTrace(StackTraceElement[] stackTraceElements) {
        return Arrays.stream(stackTraceElements)
            .map(StackTraceElement::toString)
            .toList();
    }

}
