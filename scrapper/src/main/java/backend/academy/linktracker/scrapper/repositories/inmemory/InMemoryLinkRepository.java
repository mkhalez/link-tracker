package backend.academy.linktracker.scrapper.repositories.inmemory;

import backend.academy.linktracker.scrapper.domain.models.LinkDomain;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import backend.academy.linktracker.scrapper.domain.models.ChatDomain;
import backend.academy.linktracker.scrapper.domain.repositories.IRepository;
import org.springframework.stereotype.Repository;

@Repository
public class InMemoryLinkRepository implements IRepository {
    private final Map<Long, Set<ChatDomain>> links = new HashMap<>();

    @Override
    public void registerChat(long chatId) {
        links.put(chatId, new HashSet<>());
    }

    @Override
    public void addLink(long chatId, ChatDomain chatDomain) {
        links.get(chatId).add(chatDomain);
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
    public Set<ChatDomain> getLinks(long chatId) {
        return links.get(chatId);
    }

    @Override
    public boolean containsChat(long chatId) {
        return links.containsKey(chatId);
    }

    @Override
    public boolean containsLink(long chatId, String link) {
        return links.get(chatId).contains(new ChatDomain(link, null));;
    }
}
