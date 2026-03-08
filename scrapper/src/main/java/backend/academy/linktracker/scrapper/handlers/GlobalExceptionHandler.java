package backend.academy.linktracker.scrapper.handlers;

import backend.academy.linktracker.scrapper.handlers.dto.ApiErrorResponse;
import backend.academy.linktracker.scrapper.handlers.dto.ScrapperProperties;
import backend.academy.linktracker.scrapper.handlers.tools.ScrapperControllerException;
import lombok.Setter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import java.util.Arrays;
import java.util.List;

@ControllerAdvice
public class GlobalExceptionHandler {
    @Setter
    private ScrapperProperties scrapperProperties;

    public GlobalExceptionHandler(ScrapperProperties scrapperProperties) {
        this.scrapperProperties = scrapperProperties;
    }

    @ExceptionHandler
    public ResponseEntity<ApiErrorResponse> catchIncorrectRequestParametersException(ScrapperControllerException e) {
        ApiErrorResponse response = new ApiErrorResponse(
            e.getDescription(),
            HttpStatus.BAD_REQUEST.toString(),
            e.getClass().getSimpleName(),
            e.getMessage(),
            getStackTrace(e.getStackTrace()));

        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler({MethodArgumentTypeMismatchException.class, HandlerMethodValidationException.class})
    public ResponseEntity<ApiErrorResponse> catchIncorrectParameterException(Exception e) {
        ApiErrorResponse response = new ApiErrorResponse(
            scrapperProperties.getIncorrectRegisteredResponseParameter(),
            HttpStatus.BAD_REQUEST.toString(),  
            e.getClass().getSimpleName(),
            e.getMessage(),
            getStackTrace(e.getStackTrace()));

        return new ResponseEntity<>(response, HttpStatus.CONFLICT);
    }

    private List<String> getStackTrace(StackTraceElement[] stackTraceElements) {
        return Arrays.stream(stackTraceElements)
            .map(StackTraceElement::toString)
            .toList();
    }



}
