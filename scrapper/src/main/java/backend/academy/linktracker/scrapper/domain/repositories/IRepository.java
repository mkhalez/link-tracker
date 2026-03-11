package backend.academy.linktracker.scrapper.domain.repositories;

import backend.academy.linktracker.scrapper.domain.models.LinkDomain;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;


public interface IRepository {
    void registerChat(long chatId);
    void addLink(long chatId, String link, List<String> tags, OffsetDateTime offsetDateTime);
    LinkDomain removeLink(long chatId, String link);
    void removeChat(long chatId);
    List<LinkDomain> getLinks(long chatId);
    boolean containsChat(long chatId);
    boolean containsLink(long chatId, String link);
    Set<Long> getRegisteredChats();
    List<String> getRegisteredLinks();
    List<Long> getChatsOfLink(String link);
    LinkDomain getLinkInformation(String link);
    void changeDateOfUpdate(String link, OffsetDateTime newDate);
}
