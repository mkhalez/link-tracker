package backend.academy.linktracker.scrapper.domain.repositories;

import backend.academy.linktracker.scrapper.domain.models.LinkDomain;
import java.net.URI;
import java.time.OffsetDateTime;
import java.util.List;

public interface LinkRepository {

    void removeLink(long chatId, URI link);

    List<LinkDomain> getLinks(long chatId);

    boolean containsSubscription(long chatId, URI link);

    List<URI> getRegisteredLinks();

    void changeDateOfUpdate(URI link, OffsetDateTime dateOfLastUpdate);

    LinkDomain getLinkInformation(URI link, long chatId);

    void addLink(long chatId, URI link, List<String> tags, OffsetDateTime offsetDateTime);
}
