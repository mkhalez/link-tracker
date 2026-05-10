package backend.academy.linktracker.scrapper.services.configuration;

import backend.academy.linktracker.grpc.bot.BotServiceGrpc;
import backend.academy.linktracker.grpc.bot.LinkUpdate;
import backend.academy.linktracker.scrapper.domain.repositories.SubscriptionRepository;
import backend.academy.linktracker.scrapper.properties.KafkaProperties;
import backend.academy.linktracker.scrapper.properties.RepositoryProperties;
import backend.academy.linktracker.scrapper.services.NoticeSender;
import backend.academy.linktracker.scrapper.services.implementation.AsyncBotNoticeSender;
import backend.academy.linktracker.scrapper.services.implementation.SyncBotNoticeSender;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaTemplate;

@Configuration
public class BotNoticeSenderConfig {

    @Bean
    @ConditionalOnProperty(prefix = "app", name = "notice-communication", havingValue = "message-broker")
    public NoticeSender kafkaNoticeSender(KafkaTemplate<String,
                                          LinkUpdate> kafkaTemplate,
                                          SubscriptionRepository subscriptionRepository,
                                          RepositoryProperties repositoryProperties,
                                          KafkaProperties kafkaProperties) {
        return new AsyncBotNoticeSender(kafkaTemplate, subscriptionRepository, repositoryProperties, kafkaProperties);
    }

    @Bean
    @ConditionalOnProperty(prefix = "app", name = "notice-communication", havingValue = "synchronized-communication")
    public NoticeSender gRpcNoticeSender(BotServiceGrpc.BotServiceBlockingStub botServiceBlockingStub,
                                         SubscriptionRepository subscriptionRepository,
                                         RepositoryProperties repositoryProperties) {
        return new SyncBotNoticeSender(botServiceBlockingStub, subscriptionRepository, repositoryProperties);
    }
}
