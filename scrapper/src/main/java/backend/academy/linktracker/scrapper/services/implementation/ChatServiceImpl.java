package backend.academy.linktracker.scrapper.services.implementation;

import backend.academy.linktracker.scrapper.domain.repositories.IRepository;
import backend.academy.linktracker.scrapper.properties.ScrapperProperties;
import backend.academy.linktracker.scrapper.domain.exceptions.ScrapperControllerException;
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

    @Override
    public void registerChat(long id) {
        if (repository.containsChat(id)) {
            final String EXCEPTION_MESSAGE = "чат с id: " + id + " уже зарегистрирован";
            throw new ScrapperControllerException(EXCEPTION_MESSAGE,
                properties.getChatExist(), HttpStatus.CONFLICT);
        }

        repository.registerChat(id);
    }

    @Override
    public void removeChat(long id) {
        if (!repository.containsChat(id)) {
            final String EXCEPTION_MESSAGE = "чат с id: " + id + " не существует";
            throw new ScrapperControllerException(EXCEPTION_MESSAGE,
                properties.getChatNotExist(), HttpStatus.NOT_FOUND);
        }

        repository.removeChat(id);
    }


}
