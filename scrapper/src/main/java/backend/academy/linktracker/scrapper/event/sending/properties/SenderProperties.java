package backend.academy.linktracker.scrapper.event.sending.properties;

import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties("app.sender")
@AllArgsConstructor
@Getter
@Validated
public class SenderProperties {
    @Positive
    private int grpcTimeout;

    @Positive
    private int kafkaTimeout;
}
