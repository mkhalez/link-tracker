package backend.academy.linktracker.scrapper.services.converter.configuration;

import io.confluent.kafka.serializers.KafkaAvroDeserializer;
import io.confluent.kafka.serializers.KafkaAvroSerializer;
import org.springframework.boot.kafka.autoconfigure.KafkaProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConverterToByteConfiguration {
    @Bean
    public KafkaAvroSerializer kafkaAvroSerializer(KafkaProperties properties) {
        KafkaAvroSerializer serializer = new KafkaAvroSerializer();
        serializer.configure(properties.getProducer().getProperties(), false);
        return serializer;
    }

    @Bean
    public KafkaAvroDeserializer kafkaAvroDeserializer(KafkaProperties properties) {
        KafkaAvroDeserializer deserializer = new KafkaAvroDeserializer();
        deserializer.configure(properties.getProducer().getProperties(), false);
        return deserializer;
    }
}
