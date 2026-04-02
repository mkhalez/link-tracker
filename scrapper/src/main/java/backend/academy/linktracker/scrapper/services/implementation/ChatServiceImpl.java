package backend.academy.linktracker.scrapper.services.implementation;

import backend.academy.linktracker.scrapper.domain.exceptions.ScrapperControllerException;
import backend.academy.linktracker.scrapper.domain.repositories.ChatRepository;
import backend.academy.linktracker.scrapper.domain.repositories.LinkRepository;
import backend.academy.linktracker.scrapper.domain.repositories.SubscriptionRepository;
import backend.academy.linktracker.scrapper.domain.repositories.TagRepository;
import backend.academy.linktracker.scrapper.services.ChatService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class ChatServiceImpl implements ChatService {
    private final ChatRepository chatRepository;
    private final LinkRepository linkRepository;
    private final TagRepository tagRepository;
    private final SubscriptionRepository subscriptionRepository;

    private static final String CHAT_EXIST = "Чат уже существует";
    private static final String CHAT_NOT_EXIST = "Чат не существует";

    public ChatServiceImpl(ChatRepository chatRepository,
                           LinkRepository linkRepository,
                           TagRepository tagRepository,
                           SubscriptionRepository subscriptionRepository) {
        this.chatRepository = chatRepository;
        this.linkRepository = linkRepository;
        this.tagRepository = tagRepository;
        this.subscriptionRepository = subscriptionRepository;
    }

    @Override
    public void registerChat(long chatId) {
        if (chatRepository.containsChat(chatId)) {
            final String EXCEPTION_MESSAGE = "чат с id: " + chatId + " уже зарегистрирован";
            log.atError()
                    .addKeyValue("action", "registerChat")
                    .addKeyValue("exception message", EXCEPTION_MESSAGE)
                    .addKeyValue("chat id", chatId)
                    .log();
            throw new ScrapperControllerException(EXCEPTION_MESSAGE, CHAT_EXIST, HttpStatus.CONFLICT);
        }

        log.atInfo()
                .addKeyValue("action", "registerChat")
                .addKeyValue("chat id", chatId)
                .log();

        chatRepository.registerChat(chatId);
    }

    @Override
    public void removeChat(long chatId) {
        if (!chatRepository.containsChat(chatId)) {
            final String EXCEPTION_MESSAGE = "чат с id: " + chatId + " не существует";
            log.atError()
                    .addKeyValue("action", "removeChat")
                    .addKeyValue("exception message", EXCEPTION_MESSAGE)
                    .addKeyValue("chat id", chatId)
                    .log();
            throw new ScrapperControllerException(EXCEPTION_MESSAGE, CHAT_NOT_EXIST, HttpStatus.NOT_FOUND);
        }

        log.atInfo()
                .addKeyValue("action", "removeChat")
                .addKeyValue("chat id", chatId)
                .log();

        var linkDomains = linkRepository.getLinksOfChat(chatId);


        subscriptionRepository.removeSubscriptionsOfChat(chatId);

        for(var linkDomain : linkDomains) {
            tagRepository.removeTagsOfChatLink(linkDomain.getLink(), chatId);

            if(!subscriptionRepository.containsSubscriptionWithLink(linkDomain.getLink())) {
                linkRepository.removeLink(linkDomain.getLink());
            }
        }

        chatRepository.removeChat(chatId);
    }
}
