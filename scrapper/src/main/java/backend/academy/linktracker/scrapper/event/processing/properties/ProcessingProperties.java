package backend.academy.linktracker.scrapper.event.processing.properties;

import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "app.processor.event")
@AllArgsConstructor
@Getter
@Validated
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
