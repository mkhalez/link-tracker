package backend.academy.linktracker.scrapper.repositories.util;

import backend.academy.linktracker.scrapper.domain.exceptions.ScrapperControllerException;
import backend.academy.linktracker.scrapper.domain.repositories.ChatRepository;
import backend.academy.linktracker.scrapper.domain.repositories.SubscriptionRepository;
import java.net.URI;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class RepositoryUtil {
    private static final String CHAT_NOT_EXIST = "Чат не существует";
    private static final String LINK_IS_ALREADY_UNTRACK = "Данная ссылка не отслеживается";
    private final ChatRepository chatRepository;
    private final SubscriptionRepository subscriptionRepository;

    public RepositoryUtil(ChatRepository chatRepository, SubscriptionRepository subscriptionRepository) {
        this.chatRepository = chatRepository;
        this.subscriptionRepository = subscriptionRepository;
    }

    public void checkChatExisting(long chatId) {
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

    public void checkSubscriptionExisting(long chatId, URI link) {
        if (!subscriptionRepository.containsSubscription(chatId, link)) {
            final String EXCEPTION_MESSAGE = "ссылка: " + link.toString() + " на данный момент не отслеживается";

            log.atError()
                    .addKeyValue("action", "checkChatExisting")
                    .addKeyValue("exception message", EXCEPTION_MESSAGE)
                    .addKeyValue("chat id", chatId)
                    .log();

            throw new ScrapperControllerException(EXCEPTION_MESSAGE, LINK_IS_ALREADY_UNTRACK, HttpStatus.NOT_FOUND);
        }
    }
}
