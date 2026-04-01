package backend.academy.linktracker.scrapper.services.implementation;

import backend.academy.linktracker.scrapper.domain.exceptions.ScrapperControllerException;
import backend.academy.linktracker.scrapper.domain.repositories.ChatRepository;
import backend.academy.linktracker.scrapper.services.ChatService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class ChatServiceImpl implements ChatService {
    private final ChatRepository repository;
    private static final String CHAT_EXIST = "Чат уже существует";
    private static final String CHAT_NOT_EXIST = "Чат не существует";

    public ChatServiceImpl(ChatRepository ChatLinkInMemoryRepositoryImpl) {
        this.repository = ChatLinkInMemoryRepositoryImpl;
    }

    @Override
    public void registerChat(long id) {
        if (repository.containsChat(id)) {
            final String EXCEPTION_MESSAGE = "чат с id: " + id + " уже зарегистрирован";
            log.atError()
                    .addKeyValue("action", "registerChat")
                    .addKeyValue("exception message", EXCEPTION_MESSAGE)
                    .addKeyValue("chat id", id)
                    .log();
            throw new ScrapperControllerException(EXCEPTION_MESSAGE, CHAT_EXIST, HttpStatus.CONFLICT);
        }

        log.atInfo()
                .addKeyValue("action", "registerChat")
                .addKeyValue("chat id", id)
                .log();

        repository.registerChat(id);
    }

    @Override
    public void removeChat(long id) {
        if (!repository.containsChat(id)) {
            final String EXCEPTION_MESSAGE = "чат с id: " + id + " не существует";
            log.atError()
                    .addKeyValue("action", "removeChat")
                    .addKeyValue("exception message", EXCEPTION_MESSAGE)
                    .addKeyValue("chat id", id)
                    .log();
            throw new ScrapperControllerException(EXCEPTION_MESSAGE, CHAT_NOT_EXIST, HttpStatus.NOT_FOUND);
        }

        log.atInfo()
                .addKeyValue("action", "removeChat")
                .addKeyValue("chat id", id)
                .log();

        repository.removeChat(id);
    }
}
