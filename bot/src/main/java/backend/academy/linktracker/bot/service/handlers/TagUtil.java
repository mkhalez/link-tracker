package backend.academy.linktracker.bot.service.handlers;

import backend.academy.linktracker.grpc.scrapper.LinkResponse;
import backend.academy.linktracker.grpc.scrapper.TagServiceGrpc;
import com.pengrad.telegrambot.request.SendMessage;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;


@Slf4j
@Getter
@Component
public class TagUtil {
    private final String TAGS_RESPONSE = "Список тегов ссылки:";
    private final String NO_TAGS = "Список тегов данной ссылки пуст";
    private final String TAGS_REQUEST = "Введите теги через запятую:";
    private final String TAGS_IS_EMPTY = "Теги остуствуют";

    public SendMessage processTags(LinkResponse linkResponse, long id) {
        if(linkResponse.getTagsList().isEmpty()) {
            log.atInfo()
                .addKeyValue("chat id", id)
                .addKeyValue("action", "process tags")
                .addKeyValue("description", NO_TAGS)
                .log();

            return new SendMessage(id, NO_TAGS);
        } else {
            String response = String.join("\n", linkResponse.getTagsList());
            response = TAGS_RESPONSE + "\n" + response;
            log.atInfo()
                .addKeyValue("chat id", id)
                .addKeyValue("action", "process tags")
                .addKeyValue("description", "not empty")
                .log();
            return new SendMessage(id, response);
        }
    }
}
