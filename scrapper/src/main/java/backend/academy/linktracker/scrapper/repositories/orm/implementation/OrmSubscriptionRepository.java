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
    public SubscribersBatch getSubscribers(int processIdentifier, int limit) {
        Pageable page =  PageRequest.of(processIdentifier, limit);
        List<SubscriberEntity> subscriberEntities = jpaSubscriptionRepository.findAllBy(page);

        int lastProcessIdentifier = processIdentifier + limit;
        Map<URI, LinkSubscriptionWithLastDateOfUpdate> subscriptionWithLastDateOfUpdateMap = new HashMap<>();

        for(var subscriberEntity : subscriberEntities) {
            URI uri = URI.create(subscriberEntity.getLinkEntity().getLink());

            LinkSubscriptionWithLastDateOfUpdate linkSubscriptionWithLastDateOfUpdate = subscriptionWithLastDateOfUpdateMap.get(uri);

            if(linkSubscriptionWithLastDateOfUpdate == null) {
                linkSubscriptionWithLastDateOfUpdate = new LinkSubscriptionWithLastDateOfUpdate(
                    uri,
                    subscriberEntity.getLinkEntity().getId(),
                    subscriberEntity.getLinkEntity().getUpdatedDateTime(),
                    new ArrayList<>()
                );

                subscriptionWithLastDateOfUpdateMap.put(uri, linkSubscriptionWithLastDateOfUpdate);
            }

            linkSubscriptionWithLastDateOfUpdate.getChatIds().add(subscriberEntity.getChatEntity().getChatId());
        }

        return new SubscribersBatch(subscriptionWithLastDateOfUpdateMap, lastProcessIdentifier);
    }
}
