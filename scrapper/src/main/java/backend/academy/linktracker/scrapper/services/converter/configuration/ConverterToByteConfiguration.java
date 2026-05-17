package backend.academy.linktracker.scrapper.services.converter.configuration;

import backend.academy.linktracker.scrapper.properties.KafkaTopicProperties;
import backend.academy.linktracker.scrapper.services.converter.ConverterToByte;
import backend.academy.linktracker.scrapper.services.converter.implementation.AvroConverter;
import backend.academy.linktracker.scrapper.services.converter.implementation.ProtoConverter;
import io.confluent.kafka.serializers.KafkaAvroSerializer;
import io.confluent.kafka.serializers.KafkaAvroSerializerConfig;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.kafka.autoconfigure.KafkaProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.util.HashMap;
import java.util.Map;

@Configuration
public class ConverterToByteConfiguration {
    @Bean
    @ConditionalOnProperty(prefix = "app", name = "notice-communication", havingValue = "message-broker")
    public ConverterToByte avroConverter(KafkaAvroSerializer serializer, KafkaTopicProperties kafkaTopicProperties) {
        return new AvroConverter(serializer, kafkaTopicProperties);
    }

    @Bean
    @ConditionalOnProperty(prefix = "app", name = "notice-communication", havingValue = "message-broker")
    public KafkaAvroSerializer kafkaAvroSerializer(KafkaProperties properties) {
        KafkaAvroSerializer serializer = new KafkaAvroSerializer();

        serializer.configure(properties.getProducer().getProperties(), false);
        return serializer;
    }

    @Bean
    @ConditionalOnProperty(prefix = "app", name = "notice-communication", havingValue = "synchronized-communication")
    public ConverterToByte protoConverter() {
        return new ProtoConverter();
    }

}
