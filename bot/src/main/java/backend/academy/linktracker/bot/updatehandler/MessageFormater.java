package backend.academy.linktracker.bot.updatehandler;

import backend.academy.linktracker.bot.updatehandler.dto.BatchLinkUpdateDTO;
import backend.academy.linktracker.grpc.bot.BatchLinkUpdate;
import backend.academy.linktracker.infrastructure.avro.BatchLinkUpdateAvro;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;
import org.springframework.web.util.HtmlUtils;

@Component
public class MessageFormater {
    private static final String DATE_PATTERN = "HH:mm:ss - dd/MM/yyyy";

    public List<String> createFormattedText(BatchLinkUpdateDTO request) {
        List<String> messages = new ArrayList<>();

        for (var linkUpdate : request.getUpdates()) {
            var formattedDateString = createFormattedDate(linkUpdate.getTimeOfCreating());

            var message = new StringBuilder()
                    .append("<b>!Новое обновление!</b>")
                    .append("\n")
                    .append("<b>Тип:</b> ")
                    .append(safe(linkUpdate.getTypeOfEvent().toString()))
                    .append("\n")
                    .append("<b>По ссылке:</b> ")
                    .append(safe(request.getUrl().toString()))
                    .append("\n")
                    .append("<b>Название:</b> ")
                    .append(safe(linkUpdate.getTitle().toString()))
                    .append("\n")
                    .append("<b>От пользователя:</b> ")
                    .append(safe(linkUpdate.getUserName().toString()))
                    .append("\n")
                    .append("<b>Время создания:</b> ")
                    .append(safe(formattedDateString))
                    .append("\n")
                    .append("<b>Описание:</b> ")
                    .append("<blockquote>")
                    .append(safe(linkUpdate.getDescriptionPreview().toString()))
                    .append("</blockquote>")
                    .append("\n")
                    .toString();

            messages.add(message);
        }

        return messages;
    }

    private String createFormattedDate(String date) {
        var dateOfCurrentServer =
            OffsetDateTime.parse(date).atZoneSameInstant(ZoneId.systemDefault());

        var formatter = DateTimeFormatter.ofPattern(DATE_PATTERN);
        return dateOfCurrentServer.format(formatter);
    }

    private String safe(String value) {
        return value == null ? "" : HtmlUtils.htmlEscape(value);
    }
}
