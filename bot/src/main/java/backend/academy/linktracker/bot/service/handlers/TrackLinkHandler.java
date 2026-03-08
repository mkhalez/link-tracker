package backend.academy.linktracker.bot.service.handlers;

import backend.academy.linktracker.bot.service.handlers.interfaces.CommandHandler;
import backend.academy.linktracker.bot.service.repository.UserContext;
import backend.academy.linktracker.bot.service.repository.interfaces.UserContextRepository;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import backend.academy.linktracker.bot.service.repository.UserState;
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
        UserContext context = repository.getContext(update.message().chat().id());

        return switch (context.state()) {
            case DEFAULT -> handleDefaultState(update);
            case WAITING_FOR_LINK -> handleWaitingLinkState(update);
            case WAITING_FOR_TAGS -> handleWaitingTagsState(update);
        };
    }

    private SendMessage handleDefaultState(Update update) {
        repository.updateState(update.message().chat().id(), UserState.WAITING_FOR_LINK, null, NAME);

        return new SendMessage((long)update.message().chat().id(), LINK_REQUEST);
    }

    private SendMessage handleWaitingLinkState(Update update) {
        repository.updateState(
                update.message().chat().id(),
                UserState.WAITING_FOR_TAGS,
                update.message().text(),
                NAME);
        return new SendMessage((long)update.message().chat().id(), TAGS_REQUEST);
    }
    
    private SendMessage handleWaitingTagsState(Update update) {
        StringBuilder builder = new StringBuilder("link: " +
            repository.getContext(update.message().chat().id()).temporaryLink() + "tags:\n");
        for(String tag : update.message().text().split(",")) {
            builder.append(tag.trim()).append("\n");
        }
        return new SendMessage((long)update.message().chat().id(), builder.toString());
    }
}
