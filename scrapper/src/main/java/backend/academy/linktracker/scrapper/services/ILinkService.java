package backend.academy.linktracker.scrapper.services;

import backend.academy.linktracker.scrapper.domain.models.LinkDomain;
import java.util.List;

public interface ILinkService {
    void registerLink(long chatId, String link, List<String> tags);

    List<LinkDomain> getLinks(long chatId);

    LinkDomain removeLink(long chatId, String link);
}
