package backend.academy.linktracker.bot.infrastructure.configuration;

import backend.academy.linktracker.bot.properties.KafkaTopicProperties;
import org.apache.kafka.common.internals.Topic;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaAdmin;

public class KafkaDlqConfig {

    @ConditionalOnProperty(prefix = "app", name = "notice-communication", havingValue = "message-broker")
    public KafkaAdmin.NewTopics createDlqTopic(KafkaTopicProperties properties) {
        var topic = TopicBuilder
            .name(properties.getTopicName() + "-dlt")
            .partitions(properties.getPartitions())
            .replicas(properties.getReplicas())
            .build();

        return new KafkaAdmin.NewTopics(topic);
    }
}
