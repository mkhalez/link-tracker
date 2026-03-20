package backend.academy.linktracker.bot.service.handlers;

import backend.academy.linktracker.bot.service.handlers.interfaces.CommandHandler;
import backend.academy.linktracker.bot.service.repository.UserContext;
import backend.academy.linktracker.bot.service.repository.interfaces.UserContextRepository;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import org.springframework.stereotype.Service;

@Service
public class TrackLinkHandler implements CommandHandler {
    private final UserContextRepository repository;
    private static final String NAME = "/track";
    private static final String DESCRIPTION = "Начать отслеживание ссылки";
    private static final String LINK_REQUEST = "Укажите ссылку на ресурс";
    private static final String TAGS_REQUEST = "При желании введите теги описывающие ресурс через запятую, если не хотите описывать ресурс тегами - введите *(звездочка)";
    private static final String CANCEL_MESSAGE = "Последний добавленный ресурс отслеживаться не будет";

    public TrackLinkHandler(UserContextRepository repository) {
        this.repository = repository;
    }

    @Override
    public String getCommand() {
        return NAME;
    }

    @Override
    public String getDescription() {
        return DESCRIPTION;
    }

    @Override
    public SendMessage handle(Update update) {
        UserContext state = repository.getContext(update.message().chat().id());

        String text = update.message().text();
        //List tags = Arrays.stream(text.split(",")).map(String::trim).toList();
    }
}
