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
    public Set<Long> getRegisteredChats() {
        return registeredChat;
    }

    @Override
    public Map<String, Set<Long>> getLinkToChat() {
        return linkToChat;
    }

    @Override
    public void removeChat(long chatId) {
        Set<LinkDomain> chatLinks = chatToLinks.get(chatId);

        chatLinks.forEach(domainLinkObject -> {
            Set<Long> observers = linkToChat.get(domainLinkObject.getLink());
            observers.remove(chatId);

            if(observers.isEmpty()) {
                linkToChat.remove(domainLinkObject.getLink());
            }
        });

        registeredChat.remove(chatId);
        chatToLinks.remove(chatId);

    }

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
    public LinkDomain removeLink(long chatId, String link) {
        Set<LinkDomain> userLinks = chatToLinks.get(chatId);
        if (userLinks == null) return null;

        LinkDomain linkToDelete = userLinks
            .stream()
            .filter(domainObject -> domainObject.getLink().equals(link))
            .findFirst()
            .orElse(null);

        userLinks.remove(linkToDelete);
        Set<Long> observers = linkToChat.get(link);
        observers.remove(chatId);

        if(observers.isEmpty()) {
            linkToChat.remove(link);

        }

        return linkToDelete;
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
        return chatToLinks.get(chatId).contains(new LinkDomain(link, null, null));
    }
}
