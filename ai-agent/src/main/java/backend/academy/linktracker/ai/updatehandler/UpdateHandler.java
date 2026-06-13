package backend.academy.linktracker.ai.updatehandler;

import backend.academy.linktracker.ai.properties.KafkaAiServiceProperties;
import backend.academy.linktracker.infrastructure.avro.BatchLinkUpdateAvro;
import backend.academy.linktracker.infrastructure.avro.FailLinkUpdateAvro;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.BackOff;
import org.springframework.kafka.annotation.KafkaHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.retrytopic.TopicSuffixingStrategy;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
@Slf4j
@KafkaListener(
        containerFactory = "aiConsumerFactory",
        topics = {"${kafka.topics.consumer-topic}"})
//@RetryableTopic(
//        backOff =
//                @BackOff(
//                        delayString = "${kafka.topics.retry-policy.backoff.delay}",
//                        multiplierString = "${kafka.topics.retry-policy.backoff.multiplier}"),
//        attempts = "${kafka.topics.retry-policy.attempts}",
//        kafkaTemplate = "dlqKafkaTemplate",
//        topicSuffixingStrategy = TopicSuffixingStrategy.SUFFIX_WITH_DELAY_VALUE,
//        include = TelegramSenderException.class)
public class UpdateHandler {
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final KafkaAiServiceProperties kafkaAiServiceProperties;
    private static final String ERROR_OF_PROCESS_LINK = "ошибка при обработки ссылки: ";

    @KafkaHandler
    public void consumeLinkUpdate(BatchLinkUpdateAvro request) {
        kafkaTemplate.send(
            kafkaAiServiceProperties.getProducerTopic(),
            request.getUrl(),
            request);

        log.atInfo().addKeyValue("url", request.getUrl()).log("received update from scrapper and send to producer topic");
    }

    @KafkaHandler
    public void consumeFailLinkUpdate(FailLinkUpdateAvro request) {
        kafkaTemplate.send(
            kafkaAiServiceProperties.getProducerTopic(),
            request.getUrl(),
            request);

        log.atInfo().addKeyValue("url", request.getUrl()).log("received fail update from scrapper");
    }
}
