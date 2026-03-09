package backend.academy.linktracker.scrapper.repository;

import backend.academy.linktracker.scrapper.repository.dto.LinkDomain;
import backend.academy.linktracker.scrapper.repository.interfaces.IRepository;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Repository;

@Repository
public class ScrapperRepository implements IRepository {
    private final Map<Long, Set<ChatDomain>> links = new HashMap<>();

    @Override
    public void registerChat(long chatId) {
        links.put(chatId, new HashSet<>());
    }

    @Override
    public void addLink(long chatId, LinkDomain linkDTO) {
        links.get(chatId).add(new ChatDomain(linkDTO.link(), linkDTO.tags()));
    }

    @Override
    public void removeLink(long chatId, String link) {
        links.get(chatId).remove(new ChatDomain(link, null));
    }

    @Override
    public void removeChat(long chatId) {
        links.remove(chatId);
    }

    @Override
    public List<LinkDomain> getLinks(long chatId) {
        return links.get(chatId)
            .stream()
            .map(entity -> new LinkDomain(entity.getLink(), entity.getTags()))
            .toList();
    }

    @Override
    public boolean containsChat(long chatId) {
        return links.containsKey(chatId);
    }

    @Override
    public boolean containsLink(long chatId, String link) {
        boolean value =  links.get(chatId).contains(new ChatDomain(link, null));
        return value;
    }
}
