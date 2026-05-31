package backend.academy.linktracker.bot.infrastructure.configuration;

import backend.academy.linktracker.bot.properties.KafkaDlqTopicProperties;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaAdmin;

@Configuration
public class KafkaDlqConfig {

    @Bean
    @ConditionalOnProperty(prefix = "app", name = "notice-communication", havingValue = "message-broker")
    public KafkaAdmin.NewTopics createDlqTopic(KafkaDlqTopicProperties properties) {
        var topic = TopicBuilder.name(properties.getTopicName())
                .partitions(properties.getPartitions())
                .replicas(properties.getReplicas())
                .build();

        return new KafkaAdmin.NewTopics(topic);
    }
}
