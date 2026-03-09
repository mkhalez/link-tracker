package backend.academy.linktracker.scrapper.repository.interfaces;

import backend.academy.linktracker.scrapper.repository.dto.LinkDomain;
import java.util.List;


public interface IRepository {
    void registerChat(long chatId);
    void removeChat(long chatId);
    boolean containsChat(long chatId);
    boolean containsLink(long chatId, String link);
    List<LinkDomain> getLinks(long chatId);
    void addLink(long chatId, LinkDomain linkDTO);
    void removeLink(long chatId, String link);

}
