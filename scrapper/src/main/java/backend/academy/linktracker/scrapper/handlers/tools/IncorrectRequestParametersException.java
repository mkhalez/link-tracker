package backend.academy.linktracker.scrapper.handlers.tools;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class IncorrectRequestParametersException extends RuntimeException{
    private final String description;
    private final HttpStatus status;
    public IncorrectRequestParametersException(String msg, String description, HttpStatus status) {
        super(msg);
        this.description = description;
        this.status = status;
    }
}
