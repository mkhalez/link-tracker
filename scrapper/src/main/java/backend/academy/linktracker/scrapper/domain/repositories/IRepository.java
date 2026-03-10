package backend.academy.linktracker.scrapper.domain.repositories;

import backend.academy.linktracker.scrapper.domain.models.LinkDomain;
import java.util.List;
import java.util.Map;
import java.util.Set;


public interface IRepository {
    void registerChat(long chatId);
    void addLink(long chatId, LinkDomain linkDomain);
    LinkDomain removeLink(long chatId, String link);
    void removeChat(long chatId);
    Set<LinkDomain> getLinks(long chatId);
    boolean containsChat(long chatId);
    boolean containsLink(long chatId, String link);
    Set<Long> getRegisteredChats();
    Map<String, Set<Long>> getLinkToChat();
}
