package backend.academy.linktracker.ai.properties;

import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "kafka.topics")
@Validated
@AllArgsConstructor
@Getter
public class KafkaAiServiceProperties {
    @NotEmpty
    private String consumerTopic;

    @NotEmpty
    private String producerTopic;
}
