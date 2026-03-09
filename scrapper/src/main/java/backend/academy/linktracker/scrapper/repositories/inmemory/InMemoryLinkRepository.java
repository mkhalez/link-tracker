package backend.academy.linktracker.scrapper.repositories.inmemory;

import backend.academy.linktracker.scrapper.domain.models.LinkDomain;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import backend.academy.linktracker.scrapper.domain.repositories.IRepository;
import org.springframework.stereotype.Repository;

@Repository
public class InMemoryLinkRepository implements IRepository {
    private final Set<Long> registeredChat = new HashSet<>();
    private final Map<Long, Set<LinkDomain>> chatToLinks = new HashMap<>();
    private final Map<String, Set<Long>> linkToChat = new HashMap<>();

    @Override
    public void registerChat(long chatId) {
        registeredChat.add(chatId);
        chatToLinks.put(chatId, new HashSet<>());
    }

    @Override
    public void addLink(long chatId, LinkDomain linkDomain) {
        chatToLinks.get(chatId).add(linkDomain);
        linkToChat.computeIfAbsent(linkDomain.getLink(), k-> new HashSet<>()).add(chatId);
    }

    @Override
    public void removeLink(long chatId, String link) {
        chatToLinks.get(chatId).remove(new LinkDomain(link, null));

    }

    @Override
    public void removeChat(long chatId) {
        Set<LinkDomain> linkDomain = chatToLinks.get(chatId);
        linkDomain.forEach(link -> linkToChat.get(link.getLink()).remove(chatId));
        registeredChat.remove(chatId);
        chatToLinks.remove(chatId);
    }

    @Override
    public Set<LinkDomain> getLinks(long chatId) {
        return chatToLinks.get(chatId);
    }

    @Override
    public boolean containsChat(long chatId) {
        return registeredChat.contains(chatId);
    }

    @Override
    public boolean containsLink(long chatId, String link) {;
        return chatToLinks.get(chatId).contains(new LinkDomain(link, null));
    }
}
