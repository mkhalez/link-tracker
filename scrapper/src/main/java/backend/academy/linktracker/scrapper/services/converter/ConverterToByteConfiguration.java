package backend.academy.linktracker.scrapper.services.converter;


import backend.academy.linktracker.scrapper.properties.KafkaTopicProperties;
import backend.academy.linktracker.scrapper.services.converter.implementation.AvroConverter;
import backend.academy.linktracker.scrapper.services.converter.implementation.ProtoConverter;
import io.confluent.kafka.serializers.KafkaAvroSerializer;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;

public class ConverterToByteConfiguration {

    @Bean
    @ConditionalOnProperty(prefix = "app", name = "notice-communication", havingValue = "synchronized-communication")
    public ConverterToByte avroConverter() {
        return new ProtoConverter();
    }

    @Bean
    @ConditionalOnProperty(prefix = "app", name = "notice-communication", havingValue = "message-broker")
    public ConverterToByte protoConverter(KafkaAvroSerializer serializer, KafkaTopicProperties kafkaTopicProperties) {
        return new AvroConverter(serializer, kafkaTopicProperties);
    }
}
