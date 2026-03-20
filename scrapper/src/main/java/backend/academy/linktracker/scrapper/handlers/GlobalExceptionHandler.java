package backend.academy.linktracker.scrapper.handlers;

import backend.academy.linktracker.scrapper.handlers.dto.ApiErrorResponse;
import backend.academy.linktracker.scrapper.handlers.tools.IncorrectRequestParametersException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import java.util.Arrays;
import java.util.List;

@ControllerAdvice
public class GlobalExceptionHandler {
    private final String DESCRIPTION = "Некорректные параметры запроса";
    @ExceptionHandler
    public ResponseEntity<ApiErrorResponse> catchIncorrectRequestParametersException(IncorrectRequestParametersException e) {
        List<String> stacktrace = Arrays.stream(e.getStackTrace())
            .map(StackTraceElement::toString)
            .toList();

        ApiErrorResponse response = new ApiErrorResponse(
            DESCRIPTION,
            HttpStatus.BAD_REQUEST.toString(),
            e.getClass().getSimpleName(),
            e.getMessage(),
            stacktrace);

        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }
}
