package backend.academy.linktracker.scrapper.domain.repositories;

import backend.academy.linktracker.scrapper.dto.LinkSubscriptionWithLastDateOfUpdate;
import backend.academy.linktracker.scrapper.dto.SubscribersBatch;
import java.net.URI;
import java.util.List;
import java.util.Map;

public interface SubscriptionRepository {
    void removeSubscription(long chatId, URI link);

    void removeSubscriptionsOfChat(long chatId);

    boolean containsSubscription(long chatId, URI link);

    void addSubscription(long chatId, URI link);

    SubscribersBatch getSubscribersOfLink(int processIdentifier, int limit, long linkId);
}
