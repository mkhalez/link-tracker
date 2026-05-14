package backend.academy.linktracker.scrapper.properties;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "kafka.topics.notification-topic")
@AllArgsConstructor
@Getter
public class KafkaTopicProperties {
    @NotEmpty
    private String topicName;

    @Positive
    private int partitions;

    @Positive
    private int replicas;
}
