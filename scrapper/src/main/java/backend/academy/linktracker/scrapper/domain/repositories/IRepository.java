package backend.academy.linktracker.scrapper.domain.repositories;

import backend.academy.linktracker.scrapper.domain.models.ChatDomain;
import java.util.List;
import java.util.Set;


public interface IRepository {
    void registerChat(long chatId);
    void removeChat(long chatId);
    boolean containsChat(long chatId);
    boolean containsLink(long chatId, String link);
    Set<ChatDomain> getLinks(long chatId);
    void addLink(long chatId, ChatDomain chatDomain);
    void removeLink(long chatId, String link);

}
