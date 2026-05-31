package backend.academy.linktracker.bot.infrastructure.exception;

public class TelegramSenderException extends RuntimeException {
    public TelegramSenderException(String message, Throwable cause) {
        super(message, cause);
    }
}
