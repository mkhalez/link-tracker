package backend.academy.linktracker.scrapper.repository.interfaces;

import backend.academy.linktracker.scrapper.repository.dto.LinkDTO;
import java.util.List;


public interface IRepository {
    void registerChat(long chatId);
    void removeChat(long chatId);
    boolean containsChat(long chatId);
    boolean containsLink(long chatId, String link);
    List<LinkDTO> getLinks(long chatId);
    void addLink(long chatId, LinkDTO linkDTO);
    void removeLink(long chatId, String link);

}
