package backend.academy.linktracker.bot.service.kafka.consumer;

import backend.academy.linktracker.bot.service.telegram.SenderMessage;
import backend.academy.linktracker.grpc.bot.LinkUpdate;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.TopicPartition;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Service;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

@AllArgsConstructor
@Slf4j
@Service
public class UpdateLinkConsumer {
    private final SenderMessage senderMessage;
    private static final String DATE_PATTERN = "HH:mm:ss - dd/MM/yyyy";

    @KafkaListener(
        containerFactory = "defaultConsumerFactory",
        topics = {"${kafka.topics.notification-topic.topic-name}"}
    )
    public void consume(LinkUpdate request, Acknowledgment acknowledgment) {
        request.getTgChatIdsList().forEach(id -> senderMessage.send(id, createFormattedText(request)));

        log.atInfo().addKeyValue("url", request.getUrl()).log("received update from scrapper");

        acknowledgment.acknowledge();
    }

    private String createFormattedText(LinkUpdate request) {
        var dateOfCurrentServer = OffsetDateTime.parse(request.getTimeOfCreating())
            .atZoneSameInstant(ZoneId.systemDefault());

        var formatter = DateTimeFormatter.ofPattern(DATE_PATTERN);
        var formattedDateString = dateOfCurrentServer.format(formatter);

        return new StringBuilder()
            .append("<b>!Новое обновление!</b>")
            .append("\n")
            .append("<b>Тип:</b> ")
            .append(request.getTypeOfIssue())
            .append("\n")
            .append("<b>По ссылке:</b> ")
            .append(request.getUrl())
            .append("\n")
            .append("<b>Название:</b> ")
            .append(request.getTitle())
            .append("\n")
            .append("<b>От пользователя:</b> ")
            .append(request.getUserName())
            .append("\n")
            .append("<b>Время создания:</b> ")
            .append(formattedDateString)
            .append("\n")
            .append("<b>Описание:</b> ")
            .append("<blockquote>")
            .append(request.getDescriptionPreview())
            .append("</blockquote>")
            .append("\n")
            .toString();
    }
}
