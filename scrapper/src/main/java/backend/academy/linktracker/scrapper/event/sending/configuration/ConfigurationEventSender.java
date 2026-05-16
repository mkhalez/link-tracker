package backend.academy.linktracker.scrapper.event.sending.configuration;

import backend.academy.linktracker.grpc.bot.BotServiceGrpc;
import backend.academy.linktracker.scrapper.event.sending.EventSender;
import backend.academy.linktracker.scrapper.event.sending.implementation.KafkaEventSender;
import backend.academy.linktracker.scrapper.event.sending.implementation.GrpcEventSender;
import backend.academy.linktracker.scrapper.event.sending.properties.SenderProperties;
import backend.academy.linktracker.scrapper.properties.KafkaTopicProperties;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.ByteArraySerializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.kafka.autoconfigure.KafkaProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;

@Configuration
public class ConfigurationEventSender {

    @Bean
    @ConditionalOnProperty(prefix = "app", name = "notice-communication", havingValue = "message-broker")
    public KafkaTemplate<String, Object> generateKafkaTemplate(KafkaProperties properties) {
        var props = properties.buildProducerProperties();

        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, ByteArraySerializer.class);

        var factory = new DefaultKafkaProducerFactory<String, Object>(props);
        return new KafkaTemplate<>(factory);
    }

    @Bean
    @ConditionalOnProperty(prefix = "app", name = "notice-communication", havingValue = "message-broker")
    public EventSender generateAsynEventSender(KafkaTemplate<String, Object> kafkaTemplate,
                                               KafkaTopicProperties kafkaTopicProperties,
                                               SenderProperties senderProperties){
        return new KafkaEventSender(kafkaTemplate, kafkaTopicProperties, senderProperties);
    }

    @Bean
    @ConditionalOnProperty(prefix = "app", name = "notice-communication", havingValue = "synchronized-communication")
    public EventSender generateSynEventSender(BotServiceGrpc.BotServiceBlockingStub botServiceBlockingStub,
                                              SenderProperties properties) {
        return new GrpcEventSender(botServiceBlockingStub, properties);
    }
}
