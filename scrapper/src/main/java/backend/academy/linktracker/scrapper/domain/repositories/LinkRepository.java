package backend.academy.linktracker.scrapper.domain.repositories;

import backend.academy.linktracker.scrapper.domain.models.LinkDomain;
import java.net.URI;
import java.time.OffsetDateTime;
import java.util.List;

public interface LinkRepository {

    List<LinkDomain> getLinksOfChat(long chatId);

    List<URI> getRegisteredLinks();

    void changeDateOfUpdate(URI link, OffsetDateTime dateOfLastUpdate);

    LinkDomain getLinkInformation(URI link, long chatId);

    void addLink(URI link, OffsetDateTime dateOfLastUpdate);

    void removeLink(URI link);

    boolean containsLink(URI link);

}
