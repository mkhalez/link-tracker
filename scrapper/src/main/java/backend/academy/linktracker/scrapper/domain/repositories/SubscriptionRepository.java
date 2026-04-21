package backend.academy.linktracker.scrapper.domain.repositories;

import backend.academy.linktracker.scrapper.dto.SubscribersBatch;
import java.net.URI;

public interface SubscriptionRepository {
    void removeSubscription(long chatId, URI link);

    boolean containsSubscription(long chatId, URI link);

    void addSubscription(long chatId, URI link);

    SubscribersBatch getSubscribersOfLink(int processIdentifier, int limit, long linkId);
}
