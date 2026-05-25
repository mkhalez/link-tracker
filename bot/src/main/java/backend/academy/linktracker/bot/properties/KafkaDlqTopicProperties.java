package backend.academy.linktracker.bot.properties;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "kafka.topics.notification-topic-dlt")
@AllArgsConstructor
@Getter
@Validated
public class KafkaDlqTopicProperties {
    @NotEmpty
    private String topicName;

    @Positive
    private int replicas;

    @Positive
    private int partitions;
}
