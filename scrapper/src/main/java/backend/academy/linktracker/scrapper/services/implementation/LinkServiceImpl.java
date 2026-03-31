package backend.academy.linktracker.scrapper.services.implementation;

import backend.academy.linktracker.scrapper.domain.exceptions.ScrapperControllerException;
import backend.academy.linktracker.scrapper.domain.models.LinkDomain;
import backend.academy.linktracker.scrapper.domain.repositories.InMemoryRepository;
import backend.academy.linktracker.scrapper.services.LinkService;
import java.net.URI;
import java.time.OffsetDateTime;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class LinkServiceImpl implements LinkService {
    private final InMemoryRepository repository;
    private static final String LINK_BEING_TRACK = "Ссылка уже отслеживается";
    private static final String CHAT_NOT_EXIST = "Чат не существует";
    private static final String LINK_IS_ALREADY_UNTRACK = "Данная ссылка и так не отслеживается";

    public LinkServiceImpl(InMemoryRepository repository) {
        this.repository = repository;
    }

    @Override
    public void registerLink(long chatId, URI link, List<String> tags) {
        checkChatExisting(chatId);

        if (repository.containsLink(chatId, link)) {
            final String EXCEPTION_MESSAGE = "ссылка: " + link + "в чате: " + chatId + "уже отслеживается";
            log.atError()
                    .addKeyValue("action", "registerLink")
                    .addKeyValue("exception message", EXCEPTION_MESSAGE)
                    .addKeyValue("chat id", chatId)
                    .addKeyValue("link", link)
                    .log();
            throw new ScrapperControllerException(EXCEPTION_MESSAGE, LINK_BEING_TRACK, HttpStatus.CONFLICT);
        }

        log.atInfo()
                .addKeyValue("action", "registerLink")
                .addKeyValue("chat id", chatId)
                .addKeyValue("link", link)
                .log();

        repository.addLink(chatId, link, tags, OffsetDateTime.now());
    }

    @Override
    public List<LinkDomain> getLinks(long chatId) {
        checkChatExisting(chatId);
        log.atInfo()
                .addKeyValue("action", "getLinks")
                .addKeyValue("chat id", chatId)
                .log();
        return repository.getLinks(chatId).stream().toList();
    }

    @Override
    public LinkDomain removeLink(long chatId, URI link) {
        checkChatExisting(chatId);
        checkLinkExisting(chatId, link);

        log.atInfo()
                .addKeyValue("action", "removeLink")
                .addKeyValue("chat id", chatId)
                .addKeyValue("link", link)
                .log();
        return repository.removeLink(chatId, link);
    }

    private void checkLinkExisting(long chatId, URI link) {
        if (!repository.containsLink(chatId, link)) {
            final String EXCEPTION_MESSAGE = "ссылка: " + link.toString() + " на данный момент и так не отслеживается";

            log.atError()
                    .addKeyValue("action", "checkChatExisting")
                    .addKeyValue("exception message", EXCEPTION_MESSAGE)
                    .addKeyValue("chat id", chatId)
                    .log();

            throw new ScrapperControllerException(EXCEPTION_MESSAGE, LINK_IS_ALREADY_UNTRACK, HttpStatus.NOT_FOUND);
        }
    }

    private void checkChatExisting(long chatId) {
        if (!repository.containsChat(chatId)) {
            final String EXCEPTION_MESSAGE = "чат с id: " + chatId + " не зарегистрирован";

            log.atError()
                    .addKeyValue("action", "checkChatExisting")
                    .addKeyValue("exception message", EXCEPTION_MESSAGE)
                    .addKeyValue("chat id", chatId)
                    .log();

            throw new ScrapperControllerException(EXCEPTION_MESSAGE, CHAT_NOT_EXIST, HttpStatus.NOT_FOUND);
        }
    }
}
