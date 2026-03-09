package backend.academy.linktracker.scrapper.handlers;

import backend.academy.linktracker.scrapper.handlers.dto.ApiErrorResponse;
import backend.academy.linktracker.scrapper.handlers.dto.ScrapperProperties;
import backend.academy.linktracker.scrapper.handlers.tools.ScrapperControllerException;
import lombok.Setter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import java.util.Arrays;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @Setter
    private ScrapperProperties scrapperProperties;

    public GlobalExceptionHandler(ScrapperProperties scrapperProperties) {
        this.scrapperProperties = scrapperProperties;
    }

    @ExceptionHandler
    public ResponseEntity<ApiErrorResponse> catchIncorrectRequestParametersException(ScrapperControllerException e) {
        String description = e.getDescription();
        HttpStatus status = e.getStatus();

        return new ResponseEntity<>(createApiErrorResponse(e, description, status.toString()), status);
    }

    @ExceptionHandler({
        MethodArgumentTypeMismatchException.class,
        HandlerMethodValidationException.class,
        MissingRequestHeaderException.class})
    public ResponseEntity<ApiErrorResponse> catchIncorrectParameterException(Exception e) {
        String description = scrapperProperties.getIncorrectResponseParameter();
        HttpStatus status = HttpStatus.BAD_REQUEST;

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
