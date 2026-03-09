package backend.academy.linktracker.scrapper.domain.exceptions;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class ScrapperControllerException extends RuntimeException{
    private final String description;
    private final HttpStatus status;
    public ScrapperControllerException(String msg, String description, HttpStatus status) {
        super(msg);
        this.description = description;
        this.status = status;
    }
}
