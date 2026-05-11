package backend.academy.linktracker.scrapper.properties;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "kafka.topics.notification-topic")
@AllArgsConstructor
@Getter
public class KafkaTopicProperties {
    private String topicName;
    private int partitions;
    private int replicas;
}
