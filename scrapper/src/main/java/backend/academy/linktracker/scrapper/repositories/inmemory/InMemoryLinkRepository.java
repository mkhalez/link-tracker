package backend.academy.linktracker.scrapper.repositories.inmemory;

import backend.academy.linktracker.scrapper.domain.models.LinkDomain;
import backend.academy.linktracker.scrapper.domain.repositories.IRepository;
import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

@Repository
@Slf4j
public class InMemoryLinkRepository implements IRepository {
    private final Set<Long> registeredChat = new HashSet<>();
    private final Map<Long, Map<String, LinkDomain>> chatToLinks = new HashMap<>();
    private final Map<String, Set<Long>> linkToChat = new HashMap<>();
    private long idGenerator = 1;
    private final String OBJECT = this.getClass().getSimpleName();

    @Override
    public void changeDateOfUpdate(String link, OffsetDateTime newDate) {
        chatToLinks.values().stream()
                .filter(linkDomainMap -> linkDomainMap.containsKey(link))
                .forEach(linkDomainMap -> linkDomainMap.get(link).setDateTime(newDate));

        log.atInfo()
                .addKeyValue("object", OBJECT)
                .addKeyValue("action", "changeDateOfUpdate")
                .addKeyValue("link", link)
                .addKeyValue("new date", newDate)
                .log();
    }

    @Override
    public boolean containsLink(long chatId, String link) {
        log.atInfo()
                .addKeyValue("object", OBJECT)
                .addKeyValue("action", "containsLink")
                .addKeyValue("link", link)
                .addKeyValue("chat id", chatId)
                .log();
        return chatToLinks.get(chatId).containsKey(link);
    }

    @Override
    public List<Long> getChatsOfLink(String link) {
        log.atInfo()
                .addKeyValue("object", OBJECT)
                .addKeyValue("action", "getChatsOfLink")
                .addKeyValue("link", link)
                .log();
        return linkToChat.get(link).stream().toList();
    }

    @Override
    public LinkDomain getLinkInformation(String link) {
        log.atInfo()
                .addKeyValue("object", OBJECT)
                .addKeyValue("action", "getLinkInformation")
                .addKeyValue("link", link)
                .log();

        return chatToLinks.values().stream()
                .filter(linkDomainMap -> linkDomainMap.containsKey(link))
                .map(linkDomainMap -> linkDomainMap.get(link))
                .findFirst()
                .orElse(null);
    }

    @Override
    public List<LinkDomain> getLinks(long chatId) {
        log.atInfo()
                .addKeyValue("object", OBJECT)
                .addKeyValue("action", "getLinks")
                .addKeyValue("chat id", chatId)
                .log();
        return chatToLinks.get(chatId).values().stream().toList();
    }

    @Override
    public LinkDomain removeLink(long chatId, String link) {
        LinkDomain linkDomain = chatToLinks.get(chatId).remove(link);
        Set<Long> observers = linkToChat.get(link);
        observers.remove(chatId);

        if (observers.isEmpty()) {
            linkToChat.remove(link);
        }

        log.atInfo()
                .addKeyValue("object", OBJECT)
                .addKeyValue("action", "removeLink")
                .addKeyValue("chat id", chatId)
                .addKeyValue("link", link)
                .log();

        return linkDomain;
    }

    @Override
    public Set<Long> getRegisteredChats() {
        log.atInfo()
                .addKeyValue("object", OBJECT)
                .addKeyValue("action", "getRegisteredChats")
                .log();
        return registeredChat;
    }

    @Override
    public List<String> getRegisteredLinks() {
        log.atInfo()
                .addKeyValue("object", OBJECT)
                .addKeyValue("action", "getRegisteredLinks")
                .log();
        return linkToChat.keySet().stream().toList();
    }

    @Override
    public void removeChat(long chatId) {
        List<LinkDomain> chatLinks = chatToLinks.get(chatId).values().stream().toList();

        chatLinks.forEach(domainLinkObject -> {
            Set<Long> observers = linkToChat.get(domainLinkObject.getLink());
            observers.remove(chatId);

            if (observers.isEmpty()) {
                linkToChat.remove(domainLinkObject.getLink());
            }
        });

        registeredChat.remove(chatId);
        chatToLinks.remove(chatId);

        log.atInfo()
                .addKeyValue("object", OBJECT)
                .addKeyValue("action", "removeChat")
                .addKeyValue("chat id", chatId)
                .log();
    }

    @Override
    public void registerChat(long chatId) {
        registeredChat.add(chatId);
        chatToLinks.put(chatId, new HashMap<>());

        log.atInfo()
                .addKeyValue("object", OBJECT)
                .addKeyValue("action", "registerChat")
                .addKeyValue("chat id", chatId)
                .log();
    }

    @Override
    public void addLink(long chatId, String link, List<String> tags, OffsetDateTime offsetDateTime) {
        LinkDomain linkDomain = new LinkDomain(link, tags, offsetDateTime, idGenerator++);
        chatToLinks.get(chatId).put(link, linkDomain);
        linkToChat.computeIfAbsent(linkDomain.getLink(), k -> new HashSet<>()).add(chatId);

        log.atInfo()
                .addKeyValue("object", OBJECT)
                .addKeyValue("action", "registerChat")
                .addKeyValue("chat id", chatId)
                .addKeyValue("link", link)
                .log();
    }

    @Override
    public boolean containsChat(long chatId) {
        return registeredChat.contains(chatId);
    }
}
