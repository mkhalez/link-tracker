package backend.academy.linktracker.scrapper.domain.repositories;

import java.net.URI;

public interface SubscriptionRepository {
    void removeSubscription(long chatId, URI link);

    void removeSubscriptionsOfChat(long chatId);

    boolean containsSubscription(long chatId, URI link);

    boolean containsSubscriptionWithLink(URI link);

    void addSubscription(long chatId, URI link);
}
