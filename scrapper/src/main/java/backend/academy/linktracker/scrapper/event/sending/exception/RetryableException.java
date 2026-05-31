package backend.academy.linktracker.scrapper.event.sending.exception;

public class RetryableException extends RuntimeException {
    public RetryableException(String message, Throwable cause) {
        super(message, cause);
    }
}
