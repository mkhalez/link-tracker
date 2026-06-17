package backend.academy.linktracker.scrapper.event.sending.exception;

public class UnRetryableException extends RuntimeException {
    public UnRetryableException(String message, Throwable cause) {
        super(message, cause);
    }

    public UnRetryableException(String message) {
        super(message);
    }
}
