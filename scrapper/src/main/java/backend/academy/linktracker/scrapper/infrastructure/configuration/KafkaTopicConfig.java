package backend.academy.linktracker.scrapper.infrastructure.configuration;

import backend.academy.linktracker.scrapper.properties.KafkaTopicProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaAdmin;

@Configuration
public class KafkaTopicConfig {

    @Bean
    KafkaAdmin.NewTopics scrapperEventTopic(KafkaTopicProperties properties) {
        var topic = TopicBuilder.name(properties.getTopicName())
                .partitions(properties.getPartitions())
                .replicas(properties.getReplicas())
                .build();

        return new KafkaAdmin.NewTopics(topic);
    }
}
