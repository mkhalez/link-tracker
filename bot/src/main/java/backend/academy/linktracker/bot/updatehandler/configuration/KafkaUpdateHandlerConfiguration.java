package backend.academy.linktracker.bot.updatehandler.configuration;

import backend.academy.linktracker.bot.domain.LinkUpdateDeserialization;
import backend.academy.linktracker.bot.service.telegram.SenderMessage;
import backend.academy.linktracker.bot.updatehandler.AsynchronizedUpdateHandler;
import backend.academy.linktracker.bot.updatehandler.MessageFormater;
import backend.academy.linktracker.bot.updatehandler.SynchronizedUpdateHandler;
import backend.academy.linktracker.grpc.bot.LinkUpdate;
import lombok.RequiredArgsConstructor;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.RoundRobinAssignor;
import org.apache.kafka.common.serialization.Deserializer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.kafka.autoconfigure.KafkaProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.config.KafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.listener.CommonLoggingErrorHandler;
import org.springframework.kafka.listener.ConcurrentMessageListenerContainer;
import org.springframework.kafka.listener.ContainerProperties;
import org.springframework.kafka.support.serializer.ErrorHandlingDeserializer;
import java.util.Map;
import java.util.function.Consumer;

@Configuration
@RequiredArgsConstructor
public class KafkaUpdateHandlerConfiguration {
    private static final String CONSUMER_GROUP_NAME = "bot-services";
    private final KafkaProperties kafkaProperties;

    private <T>ConsumerFactory<String, T> consumerFactory(Class<? extends Deserializer<T>> deserializerClass,
                                                          Consumer<Map<String, Object>> propsModifier) {
        var props = kafkaProperties.buildConsumerProperties();

        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, ErrorHandlingDeserializer.class);
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, ErrorHandlingDeserializer.class);
        props.put(ErrorHandlingDeserializer.KEY_DESERIALIZER_CLASS, StringDeserializer.class);
        props.put(ErrorHandlingDeserializer.VALUE_DESERIALIZER_CLASS, deserializerClass);
        props.put(ConsumerConfig.PARTITION_ASSIGNMENT_STRATEGY_CONFIG, RoundRobinAssignor.class.getName());

        propsModifier.accept(props);
        return new DefaultKafkaConsumerFactory<>(props);
    }

    @Bean("defaultConsumerFactory")
    @ConditionalOnProperty(prefix = "app", name = "notice-communication", havingValue = "message-broker")
    public KafkaListenerContainerFactory<ConcurrentMessageListenerContainer<String, LinkUpdate>> defaultConsumerFactory() {
        var factory = new ConcurrentKafkaListenerContainerFactory<String, LinkUpdate>();
        factory.setConsumerFactory(consumerFactory(
            LinkUpdateDeserialization.class,
            props -> props.put(ConsumerConfig.GROUP_ID_CONFIG, CONSUMER_GROUP_NAME)
        ));

        factory.getContainerProperties().setAckMode(ContainerProperties.AckMode.MANUAL);
        factory.setCommonErrorHandler(new CommonLoggingErrorHandler());
        factory.setAutoStartup(true);
        factory.setConcurrency(3);

        return factory;
    }

    @Bean
    @ConditionalOnProperty(prefix = "app", name = "notice-communication", havingValue = "message-broker")
    public AsynchronizedUpdateHandler createAsynchronizedUpdateHandler(SenderMessage senderMessage, MessageFormater messageFormater) {
        return new AsynchronizedUpdateHandler(senderMessage, messageFormater);
    }

    @Bean
    @ConditionalOnProperty(prefix = "app", name = "notice-communication", havingValue = "synchronized-communication")
    public SynchronizedUpdateHandler createSynchronizedUpdateHandler(SenderMessage senderMessage, MessageFormater messageFormater) {
        return new SynchronizedUpdateHandler(senderMessage, messageFormater);
    }
}
