package backend.academy.linktracker.scrapper.domain.repositories;

import backend.academy.linktracker.scrapper.domain.models.LinkDomain;
import backend.academy.linktracker.scrapper.dto.LinkBatch;
import backend.academy.linktracker.scrapper.dto.LinkWithUpdateDate;
import java.net.URI;
import java.time.OffsetDateTime;
import java.util.List;

public interface LinkRepository {

    List<LinkDomain> getLinksOfChat(long chatId);

//    void changeDateOfUpdate(List<LinkWithUpdateDate> linksWithUpdateDate);

    void changeDateOfUpdate(LinkWithUpdateDate linkWithUpdateDate);

    LinkDomain getLinkInformation(URI link, long chatId);

    void addLink(URI link, OffsetDateTime dateOfLastUpdate);

    void removeLink(URI link);

    void removeLinks(List<LinkDomain> linkDomains);

    LinkBatch getLinks(int processIdentifier, int limit);
}
