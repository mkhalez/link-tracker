package backend.academy.linktracker.ai.updatehandler;

import backend.academy.linktracker.ai.properties.KafkaAiServiceProperties;
import backend.academy.linktracker.ai.services.MessageProcessor;
import backend.academy.linktracker.infrastructure.avro.BatchLinkUpdateAvro;
import backend.academy.linktracker.infrastructure.avro.FailLinkUpdateAvro;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.kafka.annotation.BackOff;
import org.springframework.kafka.annotation.KafkaHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.retrytopic.TopicSuffixingStrategy;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@KafkaListener(
        containerFactory = "aiConsumerFactory",
        topics = {"${kafka.topics.consumer-topic}"})
public class UpdateHandler {
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final KafkaAiServiceProperties kafkaAiServiceProperties;
    private final MessageProcessor messageProcessor;

    public UpdateHandler(KafkaTemplate<String, Object> kafkaTemplate,
                         KafkaAiServiceProperties kafkaAiServiceProperties,
                         @Qualifier("filter") MessageProcessor messageProcessor) {
        this.kafkaTemplate = kafkaTemplate;
        this.kafkaAiServiceProperties = kafkaAiServiceProperties;
        this.messageProcessor = messageProcessor;
    }

    @KafkaHandler
    public void consumeLinkUpdate(BatchLinkUpdateAvro request) {
        try {
            request = messageProcessor.process(request);

            if(!request.getUpdates().isEmpty()) {
                kafkaTemplate.send(
                    kafkaAiServiceProperties.getProducerTopic(),
                    request.getUrl(),
                    request);

                log.atInfo()
                    .addKeyValue("url", request.getUrl())
                    .log("received update from scrapper and send to producer topic");
            }
        } catch (Exception e) {
            log.atError()
                .addKeyValue("event", "process batch link update request")
                .setCause(e)
                .log();
        }
    }

    @KafkaHandler
    public void consumeFailLinkUpdate(FailLinkUpdateAvro request) {
        kafkaTemplate.send(
            kafkaAiServiceProperties.getProducerTopic(),
            request.getUrl(),
            request);

        log.atInfo()
            .addKeyValue("url", request.getUrl())
            .log("received fail update from scrapper");
    }
}
