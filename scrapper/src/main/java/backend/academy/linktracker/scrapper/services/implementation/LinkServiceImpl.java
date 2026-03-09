package backend.academy.linktracker.scrapper.services.implementation;

import backend.academy.linktracker.scrapper.domain.exceptions.ScrapperControllerException;
import backend.academy.linktracker.scrapper.domain.models.ChatDomain;
import backend.academy.linktracker.scrapper.domain.repositories.IRepository;
import backend.academy.linktracker.scrapper.properties.ScrapperProperties;
import backend.academy.linktracker.scrapper.services.ILinkService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@AllArgsConstructor
@Slf4j
public class LinkServiceImpl implements ILinkService {
    private IRepository repository;
    private ScrapperProperties properties;

    @Override
    public void registerLink(long chatId, String link, List<String> tags) {

        checkChatExisting(chatId);

        if(repository.containsLink(chatId, link)) {
            final String EXCEPTION_MESSAGE = "ссылка: " + link + "в чате: " + chatId + "уже отслеживается";

            throw new ScrapperControllerException(EXCEPTION_MESSAGE,
                properties.getLinkBeingTrack(), HttpStatus.CONFLICT);
        }

        repository.addLink(chatId, new ChatDomain(link, tags));


    }

    @Override
    public List<ChatDomain>  getLinks(long chatId) {
        checkChatExisting(chatId);

        return repository.getLinks(chatId).stream().toList();
    }

    private void checkChatExisting(long chatId) {
        if(!repository.containsChat(chatId)) {
            final String EXCEPTION_MESSAGE = "чат с id: " + chatId + " не зарегистрирован";

            throw new ScrapperControllerException(EXCEPTION_MESSAGE,
                properties.getChatNotExist(), HttpStatus.NOT_FOUND);
        }
    }

}
