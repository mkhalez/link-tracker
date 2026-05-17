package backend.academy.linktracker.bot.updatehandler;

import backend.academy.linktracker.grpc.bot.BatchLinkUpdate;
import backend.academy.linktracker.infrastructure.avro.BatchLinkUpdateAvro;
import backend.academy.linktracker.infrastructure.avro.LinkUpdateAvro;
import backend.academy.linktracker.grpc.bot.LinkUpdate;
import org.springframework.stereotype.Component;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Component
public class MessageFormater {
    protected final String ERROR_OF_PROCESS_LINK = "ошибка при обработки ссылки: ";
    private static final String DATE_PATTERN = "HH:mm:ss - dd/MM/yyyy";

    public List<String> createFormattedText(BatchLinkUpdate request) {
        List<String> messages = new ArrayList<>();

        for(var linkUpdate : request.getUpdatesList()) {
            var dateOfCurrentServer = OffsetDateTime.parse(linkUpdate.getTimeOfCreating())
                .atZoneSameInstant(ZoneId.systemDefault());

            var formatter = DateTimeFormatter.ofPattern(DATE_PATTERN);
            var formattedDateString = dateOfCurrentServer.format(formatter);

            var message = new StringBuilder()
                .append("<b>!Новое обновление!</b>")
                .append("\n")
                .append("<b>Тип:</b> ")
                .append(linkUpdate.getTypeOfEvent())
                .append("\n")
                .append("<b>По ссылке:</b> ")
                .append(request.getUrl())
                .append("\n")
                .append("<b>Название:</b> ")
                .append(linkUpdate.getTitle())
                .append("\n")
                .append("<b>От пользователя:</b> ")
                .append(linkUpdate.getUserName())
                .append("\n")
                .append("<b>Время создания:</b> ")
                .append(formattedDateString)
                .append("\n")
                .append("<b>Описание:</b> ")
                .append("<blockquote>")
                .append(linkUpdate.getDescriptionPreview())
                .append("</blockquote>")
                .append("\n")
                .toString();

            messages.add(message);
        }
        return messages;
    }

    public List<String> createFormattedText(BatchLinkUpdateAvro request) {
        List<String> messages = new ArrayList<>();

        for(var linkUpdate : request.getUpdates()) {
            var dateOfCurrentServer = OffsetDateTime.parse(linkUpdate.getTimeOfCreating())
                .atZoneSameInstant(ZoneId.systemDefault());

            var formatter = DateTimeFormatter.ofPattern(DATE_PATTERN);
            var formattedDateString = dateOfCurrentServer.format(formatter);

            var message = new StringBuilder()
                .append("<b>!Новое обновление!</b>")
                .append("\n")
                .append("<b>Тип:</b> ")
                .append(linkUpdate.getTypeOfEvent())
                .append("\n")
                .append("<b>По ссылке:</b> ")
                .append(request.getUrl())
                .append("\n")
                .append("<b>Название:</b> ")
                .append(linkUpdate.getTitle())
                .append("\n")
                .append("<b>От пользователя:</b> ")
                .append(linkUpdate.getUserName())
                .append("\n")
                .append("<b>Время создания:</b> ")
                .append(formattedDateString)
                .append("\n")
                .append("<b>Описание:</b> ")
                .append("<blockquote>")
                .append(linkUpdate.getDescriptionPreview())
                .append("</blockquote>")
                .append("\n")
                .toString();

            messages.add(message);
        }

        return messages;
    }
}
