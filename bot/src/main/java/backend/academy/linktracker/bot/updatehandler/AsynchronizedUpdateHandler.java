package backend.academy.linktracker.bot.updatehandler;

import backend.academy.linktracker.bot.service.telegram.SenderMessage;
import backend.academy.linktracker.grpc.bot.LinkUpdate;
import backend.academy.linktracker.infrastructure.avro.LinkUpdateAvro;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;

@RequiredArgsConstructor
@Slf4j
public class AsynchronizedUpdateHandler {
    private final SenderMessage senderMessage;
    private final MessageFormater messageFormater;

    @KafkaListener(
        containerFactory = "defaultConsumerFactory",
        topics = {"${kafka.topics.notification-topic.topic-name}"}
    )
    public void consumeLinkUpdate(LinkUpdateAvro request, Acknowledgment acknowledgment) {
        request.getTgChatIds().forEach(id -> senderMessage.send(id, messageFormater.createFormattedText(request)));

        log.atInfo().addKeyValue("url", request.getUrl()).log("received update from scrapper");

        acknowledgment.acknowledge();
    }

}
