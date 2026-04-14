package backend.academy.linktracker.scrapper.repositories.orm.implementation;

import backend.academy.linktracker.scrapper.domain.jpa.entity.ChatEntity;
import backend.academy.linktracker.scrapper.domain.jpa.entity.LinkEntity;
import backend.academy.linktracker.scrapper.domain.jpa.entity.SubscriberEntity;
import backend.academy.linktracker.scrapper.domain.repositories.SubscriptionRepository;
import backend.academy.linktracker.scrapper.dto.LinkSubscriptionWithLastDateOfUpdate;
import backend.academy.linktracker.scrapper.dto.SubscribersBatch;
import backend.academy.linktracker.scrapper.repositories.orm.JpaChatRepository;
import backend.academy.linktracker.scrapper.repositories.orm.JpaLinkRepository;
import backend.academy.linktracker.scrapper.repositories.orm.JpaSubscriptionRepository;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import java.net.URI;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@AllArgsConstructor
public class OrmSubscriptionRepository implements SubscriptionRepository {
    private final JpaSubscriptionRepository jpaSubscriptionRepository;
    private final JpaLinkRepository jpaLinkRepository;
    private final JpaChatRepository jpaChatRepository;

    @Override
    public void removeSubscription(long chatId, URI link) {
        jpaSubscriptionRepository.removeSubscription(chatId, link.toString());
    }

    @Override
    public void removeSubscriptionsOfChat(long chatId) {
        jpaSubscriptionRepository.removeSubscriptionOfChat(chatId);
    }

    @Override
    public boolean containsSubscription(long chatId, URI link) {
        return jpaSubscriptionRepository.existsByChatEntity_ChatIdAndLinkEntity_Link(chatId, link.toString());
    }

    @Override
    public void addSubscription(long chatId, URI link) {
        ChatEntity chatEntity = jpaChatRepository.getReferenceById(chatId);
        LinkEntity linkEntity = jpaLinkRepository.getReferenceByLink(link.toString());
        SubscriberEntity subscriberEntity = new SubscriberEntity(null, chatEntity, linkEntity);

        jpaSubscriptionRepository.save(subscriberEntity);
    }

    @Override
    public SubscribersBatch getSubscribersOfLink(int processIdentifier, int limit, long linkId) {
        Pageable page =  PageRequest.of(processIdentifier, limit, Sort.by("id"));
        List<ChatEntity> chatEntitiesToNotice = jpaSubscriptionRepository.findAllChatsByLinkId(linkId, page);

        int lastProcessIdentifier = processIdentifier + limit;
        List<Long> chatIdToNotice = chatEntitiesToNotice.stream()
            .map(ChatEntity::getChatId)
            .toList();

        return new SubscribersBatch(chatIdToNotice, lastProcessIdentifier);
    }
}
