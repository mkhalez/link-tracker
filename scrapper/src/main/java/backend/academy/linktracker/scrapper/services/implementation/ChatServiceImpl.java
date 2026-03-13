package backend.academy.linktracker.scrapper.services.implementation;

import backend.academy.linktracker.scrapper.domain.exceptions.ScrapperControllerException;
import backend.academy.linktracker.scrapper.domain.repositories.IRepository;
import backend.academy.linktracker.scrapper.properties.ScrapperProperties;
import backend.academy.linktracker.scrapper.services.IChatService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
@Slf4j
public class ChatServiceImpl implements IChatService {
    private final IRepository repository;
    private final ScrapperProperties properties;
    private final String OBJECT = this.getClass().getSimpleName();

    @Override
    public void registerChat(long id) {
        if (repository.containsChat(id)) {
            final String EXCEPTION_MESSAGE = "чат с id: " + id + " уже зарегистрирован";
            log.atError()
                    .addKeyValue("object", OBJECT)
                    .addKeyValue("action", "registerChat")
                    .addKeyValue("exception message", EXCEPTION_MESSAGE)
                    .addKeyValue("chat id", id)
                    .log();
            throw new ScrapperControllerException(EXCEPTION_MESSAGE, properties.getChatExist(), HttpStatus.CONFLICT);
        }

        log.atInfo()
                .addKeyValue("object", OBJECT)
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
                    .addKeyValue("object", OBJECT)
                    .addKeyValue("action", "removeChat")
                    .addKeyValue("exception message", EXCEPTION_MESSAGE)
                    .addKeyValue("chat id", id)
                    .log();
            throw new ScrapperControllerException(
                    EXCEPTION_MESSAGE, properties.getChatNotExist(), HttpStatus.NOT_FOUND);
        }

        log.atInfo()
                .addKeyValue("object", OBJECT)
                .addKeyValue("action", "removeChat")
                .addKeyValue("chat id", id)
                .log();

        repository.removeChat(id);
    }
}
