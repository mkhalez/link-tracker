package backend.academy.linktracker.scrapper.domain.exceptions;

import java.io.Serial;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class ScrapperControllerException extends RuntimeException {
    private final String description;
    private final HttpStatus status;

    @Serial
    private static final long serialVersionUID = 1L;

    public ScrapperControllerException(String msg, String description, HttpStatus status) {
        super(msg);
        this.description = description;
        this.status = status;
    }
}
