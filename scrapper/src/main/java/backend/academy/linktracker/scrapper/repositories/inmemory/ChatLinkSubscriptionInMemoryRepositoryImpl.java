package backend.academy.linktracker.scrapper.repositories.inmemory;

import backend.academy.linktracker.scrapper.domain.models.ChatDomain;
import backend.academy.linktracker.scrapper.domain.models.LinkDomain;
import backend.academy.linktracker.scrapper.domain.repositories.InMemoryRepository;
import java.net.URI;
import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

@Repository
@Slf4j
public class ChatLinkSubscriptionInMemoryRepositoryImpl implements InMemoryRepository {
    private final Set<ChatDomain> registeredChat = new HashSet<>();
    private final Map<ChatDomain, Map<URI, LinkDomain>> chatToLinks = new HashMap<>();
    private final Map<URI, Set<ChatDomain>> linkToChat = new HashMap<>();
    private static final long START_ID = 1;
    private long idGenerator = START_ID;

    @Override
    public void changeDateOfUpdate(URI link, OffsetDateTime newDate) {
        chatToLinks.values().stream()
                .filter(linkDomainMap -> linkDomainMap.containsKey(link))
                .forEach(linkDomainMap -> linkDomainMap.get(link).setUpdatedDateTime(newDate));

        log.atInfo()
                .addKeyValue("action", "changeDateOfUpdate")
                .addKeyValue("link", link)
                .addKeyValue("new date", newDate)
                .log();
    }

    @Override
    public boolean containsLink(long chatId, URI link) {
        ChatDomain chat = new ChatDomain(chatId);
        log.atInfo()
                .addKeyValue("action", "containsLink")
                .addKeyValue("link", link)
                .addKeyValue("chat id", chatId)
                .log();
        return chatToLinks.get(chat).containsKey(link);
    }

    @Override
    public List<Long> getChatsOfLink(URI link) {
        log.atInfo()
                .addKeyValue("action", "getChatsOfLink")
                .addKeyValue("link", link)
                .log();
        return linkToChat.get(link).stream().map(ChatDomain::getId).toList();
    }

    @Override
    public LinkDomain getLinkInformation(URI link) {
        log.atInfo()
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
        ChatDomain chat = new ChatDomain(chatId);
        log.atInfo()
                .addKeyValue("action", "getLinks")
                .addKeyValue("chat id", chatId)
                .log();
        return chatToLinks.get(chat).values().stream().toList();
    }

    @Override
    public LinkDomain removeLink(long chatId, URI link) {
        ChatDomain chat = new ChatDomain(chatId);
        LinkDomain linkDomain = chatToLinks.get(chat).remove(link);
        Set<Long> observers = linkToChat.get(link).stream()
            .map(ChatDomain::getId)
            .collect(Collectors.toSet());
        observers.remove(chat);

        if (observers.isEmpty()) {
            linkToChat.remove(link);
        }

        log.atInfo()
                .addKeyValue("action", "removeLink")
                .addKeyValue("chat id", chatId)
                .addKeyValue("link", link)
                .log();

        return linkDomain;
    }

    @Override
    public Set<Long> getRegisteredChats() {
        log.atInfo().addKeyValue("action", "getRegisteredChats").log();
        return registeredChat.stream().map(ChatDomain::getId).collect(Collectors.toSet());
    }

    @Override
    public List<URI> getRegisteredLinks() {
        log.atInfo().addKeyValue("action", "getRegisteredLinks").log();
        return linkToChat.keySet().stream().toList();
    }

    @Override
    public void removeChat(long chatId) {
        ChatDomain chat = new ChatDomain(chatId);
        List<LinkDomain> chatLinks = chatToLinks.get(chat).values().stream().toList();

        chatLinks.forEach(domainLinkObject -> {
            Set<Long> observers = linkToChat.get(domainLinkObject.getLink()).stream()
                .map(ChatDomain::getId)
                .collect(Collectors.toSet());
            observers.remove(chat);

            if (observers.isEmpty()) {
                linkToChat.remove(domainLinkObject.getLink());
            }
        });

        registeredChat.remove(chat);
        chatToLinks.remove(chat);

        log.atInfo()
                .addKeyValue("action", "removeChat")
                .addKeyValue("chat id", chatId)
                .log();
    }

    @Override
    public void registerChat(long chatId) {
        ChatDomain newChat = new ChatDomain(chatId);
        registeredChat.add(newChat);
        chatToLinks.put(newChat, new HashMap<>());

        log.atInfo()
                .addKeyValue("action", "registerChat")
                .addKeyValue("chat id", chatId)
                .log();
    }

    @Override
    public void addLink(long chatId, URI link, List<String> tags, OffsetDateTime offsetDateTime) {
        LinkDomain linkDomain = new LinkDomain(link, tags, offsetDateTime, idGenerator++);
        ChatDomain chat = new ChatDomain(chatId);
        chatToLinks.get(chat).put(link, linkDomain);
        linkToChat.computeIfAbsent(linkDomain.getLink(), k -> new HashSet<>()).add(new ChatDomain(chatId));

        log.atInfo()
                .addKeyValue("action", "registerChat")
                .addKeyValue("chat id", chatId)
                .addKeyValue("link", link)
                .log();
    }

    @Override
    public boolean containsChat(long chatId) {
        ChatDomain chat = new ChatDomain(chatId);
        return registeredChat.contains(chat);
    }
}
