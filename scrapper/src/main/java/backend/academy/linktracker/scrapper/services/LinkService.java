package backend.academy.linktracker.scrapper.services;

import backend.academy.linktracker.scrapper.domain.models.LinkDomain;
import java.net.URI;
import java.util.List;

public interface LinkService {
    void registerLink(long chatId, URI link, List<String> tags);

    List<LinkDomain> getLinksOfChat(long chatId);

    LinkDomain removeLink(long chatId, URI link);

}
