package backend.academy.linktracker.bot.updatehandler;

import backend.academy.linktracker.infrastructure.avro.LinkUpdateAvro;
import backend.academy.linktracker.grpc.bot.LinkUpdate;
import org.springframework.stereotype.Component;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

@Component
public class MessageFormater {
    protected final String ERROR_OF_PROCESS_LINK = "ошибка при обработки ссылки: ";
    private static final String DATE_PATTERN = "HH:mm:ss - dd/MM/yyyy";

    public String createFormattedText(LinkUpdate request) {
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

    public String createFormattedText(LinkUpdateAvro request) {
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
