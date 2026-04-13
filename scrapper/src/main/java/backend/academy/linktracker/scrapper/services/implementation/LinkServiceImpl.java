package backend.academy.linktracker.scrapper.services.implementation;

import backend.academy.linktracker.scrapper.domain.exceptions.ScrapperControllerException;
import backend.academy.linktracker.scrapper.domain.models.LinkDomain;
import backend.academy.linktracker.scrapper.domain.repositories.ChatRepository;
import backend.academy.linktracker.scrapper.domain.repositories.LinkRepository;
import backend.academy.linktracker.scrapper.domain.repositories.SubscriptionRepository;
import backend.academy.linktracker.scrapper.domain.repositories.TagRepository;
import backend.academy.linktracker.scrapper.services.LinkService;
import java.net.URI;
import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class LinkServiceImpl implements LinkService {
    private final LinkRepository linkRepository;
    private final ChatRepository chatRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final TagRepository tagRepository;

    private static final String LINK_BEING_TRACK = "Ссылка уже отслеживается";
    private static final String CHAT_NOT_EXIST = "Чат не существует";
    private static final String LINK_IS_ALREADY_UNTRACK = "Данная ссылка и так не отслеживается";

    public LinkServiceImpl(LinkRepository linkRepository,
                           ChatRepository chatRepository,
                           SubscriptionRepository subscriptionRepository,
                           TagRepository tagRepository) {
        this.linkRepository = linkRepository;
        this.chatRepository = chatRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.tagRepository = tagRepository;
    }

    @Override
    public void registerLink(long chatId, URI link, List<String> tags) {
        checkChatExisting(chatId);

        if (subscriptionRepository.containsSubscription(chatId, link)) {
            final String EXCEPTION_MESSAGE = "ссылка: " + link + "в чате: " + chatId + "уже отслеживается";
            log.atError()
                    .addKeyValue("action", "registerLink")
                    .addKeyValue("exception message", EXCEPTION_MESSAGE)
                    .addKeyValue("chat id", chatId)
                    .addKeyValue("link", link)
                    .log();
            throw new ScrapperControllerException(EXCEPTION_MESSAGE, LINK_BEING_TRACK, HttpStatus.CONFLICT);
        }

        linkRepository.addLink(link, OffsetDateTime.now());
        log.atInfo()
            .addKeyValue("action", "add link")
            .addKeyValue("chat id", chatId)
            .addKeyValue("link", link)
            .log();

        subscriptionRepository.addSubscription(chatId, link);
        log.atInfo()
            .addKeyValue("action", "add suscription")
            .addKeyValue("chat id", chatId)
            .addKeyValue("link", link)
            .log();

        tagRepository.addTags(tags, link, chatId);
        log.atInfo()
            .addKeyValue("action", "add tags")
            .addKeyValue("chat id", chatId)
            .addKeyValue("link", link)
            .log();
    }

    @Override
    public List<LinkDomain> getLinksOfChat(long chatId) {
        checkChatExisting(chatId);
        log.atInfo()
                .addKeyValue("action", "getLinks")
                .addKeyValue("chat id", chatId)
                .log();
        return linkRepository.getLinksOfChat(chatId);
    }

    @Override
    @Transactional
    public LinkDomain removeLink(long chatId, URI link) {
        checkChatExisting(chatId);
        checkSubscriptionExisting(chatId, link);

        LinkDomain linkDomain = linkRepository.getLinkInformation(link, chatId);
        subscriptionRepository.removeSubscription(chatId, link);
        log.atInfo()
            .addKeyValue("action", "remove subscription")
            .addKeyValue("chat id", chatId)
            .addKeyValue("link", link)
            .log();

        tagRepository.removeTagsOfChatLink(link, chatId);
        log.atInfo()
            .addKeyValue("action", "remove tags")
            .addKeyValue("chat id", chatId)
            .addKeyValue("link", link)
            .log();

        linkRepository.removeLink(link);
        log.atInfo()
            .addKeyValue("action", "remove link")
            .addKeyValue("chat id", chatId)
            .addKeyValue("link", link)
            .log();

        return linkDomain;
    }

    private void checkSubscriptionExisting(long chatId, URI link) {
        if (!subscriptionRepository.containsSubscription(chatId, link)) {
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
        if (!chatRepository.containsChat(chatId)) {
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
