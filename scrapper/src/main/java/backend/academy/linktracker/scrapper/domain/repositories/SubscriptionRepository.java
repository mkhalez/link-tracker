package backend.academy.linktracker.scrapper.domain.repositories;

import backend.academy.linktracker.scrapper.domain.models.LinkDomain;
import java.net.URI;
import java.util.List;

public interface SubscriptionRepository {
    List<Long> getChatsOfLink(URI link);

    LinkDomain getLinkInformation(URI link);
}
