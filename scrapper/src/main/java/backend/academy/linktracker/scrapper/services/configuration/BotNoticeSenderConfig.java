package backend.academy.linktracker.scrapper.services.configuration;

import backend.academy.linktracker.grpc.bot.BotServiceGrpc;
import backend.academy.linktracker.grpc.bot.LinkUpdate;
import backend.academy.linktracker.scrapper.domain.repositories.SubscriptionRepository;
import backend.academy.linktracker.scrapper.domain.serialization.LinkUpdateSerializer;
import backend.academy.linktracker.scrapper.properties.KafkaTopicProperties;
import backend.academy.linktracker.scrapper.properties.RepositoryProperties;
import backend.academy.linktracker.scrapper.services.NoticeSender;
import backend.academy.linktracker.scrapper.services.implementation.AsyncBotNoticeSender;
import backend.academy.linktracker.scrapper.services.implementation.SyncBotNoticeSender;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.RoundRobinPartitioner;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.kafka.autoconfigure.KafkaProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;

@Configuration
public class BotNoticeSenderConfig {

    @Bean
    @ConditionalOnProperty(prefix = "app", name = "notice-communication", havingValue = "synchronized-communication")
    public NoticeSender gRpcNoticeSender(BotServiceGrpc.BotServiceBlockingStub botServiceBlockingStub,
                                         SubscriptionRepository subscriptionRepository,
                                         RepositoryProperties repositoryProperties) {
        return new SyncBotNoticeSender(botServiceBlockingStub, subscriptionRepository, repositoryProperties);
    }

    @Bean
    @ConditionalOnProperty(prefix = "app", name = "notice-communication", havingValue = "message-broker")
    public NoticeSender kafkaNoticeSender(KafkaTemplate<String,
                                          LinkUpdate> kafkaTemplate,
                                          SubscriptionRepository subscriptionRepository,
                                          RepositoryProperties repositoryProperties,
                                          KafkaTopicProperties kafkaProperties) {
        return new AsyncBotNoticeSender(kafkaTemplate, subscriptionRepository, repositoryProperties, kafkaProperties);
    }

    @Bean
    @ConditionalOnProperty(prefix = "app", name = "notice-communication", havingValue = "message-broker")
    public KafkaTemplate<String, LinkUpdate> generateKafkaTemplate(KafkaProperties properties) {
        var props = properties.buildProducerProperties();

        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, LinkUpdateSerializer.class);
        props.put(ProducerConfig.PARTITIONER_CLASS_CONFIG, RoundRobinPartitioner.class);

        var factory = new DefaultKafkaProducerFactory<String, LinkUpdate>(props);
        return new KafkaTemplate<>(factory);
    }
}
