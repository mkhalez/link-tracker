package backend.academy.linktracker.scrapper.event.sending.properties;

import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;

@ConditionalOnProperty("app.sender")
@AllArgsConstructor
@Getter
public class SenderProperties {
    @Positive
    private int grpcTimeout;

    @Positive
    private int kafkaTimeout;
}
