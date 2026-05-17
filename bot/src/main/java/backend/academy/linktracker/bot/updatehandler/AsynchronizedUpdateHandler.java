package backend.academy.linktracker.bot.updatehandler;

import backend.academy.linktracker.bot.infrastructure.exception.TelegramSenderException;
import backend.academy.linktracker.bot.service.telegram.SenderMessage;
import backend.academy.linktracker.grpc.bot.LinkUpdate;
import backend.academy.linktracker.infrastructure.avro.BatchLinkUpdateAvro;
import backend.academy.linktracker.infrastructure.avro.FailLinkUpdateAvro;
import backend.academy.linktracker.infrastructure.avro.LinkUpdateAvro;
import com.google.protobuf.Empty;
import com.pengrad.telegrambot.TelegramException;
import jakarta.xml.bind.ValidationException;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.BackOff;
import org.springframework.kafka.annotation.KafkaHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.retrytopic.TopicSuffixingStrategy;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.kafka.support.serializer.DeserializationException;
import javax.sql.rowset.serial.SerialException;
import java.net.SocketTimeoutException;

@RequiredArgsConstructor
@Slf4j
@KafkaListener(
    containerFactory = "defaultConsumerFactory",
    topics = {"${kafka.topics.notification-topic.topic-name}"}
)
@RetryableTopic(
    backOff = @BackOff(delayString = "${kafka.topics.retry-policy.backoff.delay}",
    multiplierString = "${kafka.topics.retry-policy.backoff.multiplier}"),
    attempts = "${kafka.topics.retry-policy.attempts}",
    kafkaTemplate = "dlqKafkaTemplate",
    topicSuffixingStrategy = TopicSuffixingStrategy.SUFFIX_WITH_DELAY_VALUE,
    include = TelegramSenderException.class
)
public class AsynchronizedUpdateHandler {
    private final SenderMessage senderMessage;
    private final MessageFormater messageFormater;
    private static final String ERROR_OF_PROCESS_LINK = "ошибка при обработки ссылки: ";

    @KafkaHandler
    public void consumeLinkUpdate(BatchLinkUpdateAvro request) {
        request.getTgChatIds().forEach(id -> senderMessage.synSend(id, messageFormater.createFormattedText(request)));

        log.atInfo().addKeyValue("url", request.getUrl()).log("received update from scrapper");
    }

    @KafkaHandler
    public void consumeFailLinkUpdate(FailLinkUpdateAvro request) {
        String response = ERROR_OF_PROCESS_LINK + request.getUrl();
        request.getTgChatIds().forEach(id -> senderMessage.synSend(id, response));

        log.atInfo().addKeyValue("url", request.getUrl()).log("received update from scrapper");

    }

}
