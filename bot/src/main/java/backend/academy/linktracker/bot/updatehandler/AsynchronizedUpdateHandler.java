package backend.academy.linktracker.bot.updatehandler;

import backend.academy.linktracker.bot.service.telegram.SenderMessage;
import backend.academy.linktracker.grpc.bot.LinkUpdate;
import backend.academy.linktracker.infrastructure.avro.FailLinkUpdateAvro;
import backend.academy.linktracker.infrastructure.avro.LinkUpdateAvro;
import com.google.protobuf.Empty;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;

@RequiredArgsConstructor
@Slf4j
@KafkaListener(
    containerFactory = "defaultConsumerFactory",
    topics = {"${kafka.topics.notification-topic.topic-name}"}
)
public class AsynchronizedUpdateHandler {
    private final SenderMessage senderMessage;
    private final MessageFormater messageFormater;
    private static final String ERROR_OF_PROCESS_LINK = "ошибка при обработки ссылки: ";

    @KafkaHandler
    public void consumeLinkUpdate(LinkUpdateAvro request, Acknowledgment acknowledgment) {
        request.getTgChatIds().forEach(id -> senderMessage.send(id, messageFormater.createFormattedText(request)));

        log.atInfo().addKeyValue("url", request.getUrl()).log("received update from scrapper");

        acknowledgment.acknowledge();
    }

    @KafkaHandler
    public void consumeFailLinkUpdate(FailLinkUpdateAvro request, Acknowledgment acknowledgment) {
        String response = ERROR_OF_PROCESS_LINK + request.getUrl();
        request.getTgChatIds().forEach(id -> senderMessage.send(id, response));

        log.atInfo().addKeyValue("url", request.getUrl()).log("received update from scrapper");

        acknowledgment.acknowledge();
    }

}
