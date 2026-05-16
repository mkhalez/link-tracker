package backend.academy.linktracker.scrapper.event.processing.properties;

import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;

@ConditionalOnProperty(prefix = "app.processor.event")
@AllArgsConstructor
@Getter
public class ProcessingProperties {
    @Positive
    private int maxAttempts;

    @Positive
    private int retrySecond;

    @Positive
    private int maxPageNumber;

    @Positive
    private int eventLimit;
}
