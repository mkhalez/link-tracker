package backend.academy.linktracker.scrapper.domain.repositories;

import backend.academy.linktracker.scrapper.domain.models.LinkDomain;
import java.net.URI;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Set;

public interface UserRepository {
    void registerChat(long chatId);

    void addLink(long chatId, URI link, List<String> tags, OffsetDateTime offsetDateTime);

    LinkDomain removeLink(long chatId, URI link);

    void removeChat(long chatId);

    List<LinkDomain> getLinks(long chatId);

    boolean containsChat(long chatId);

    boolean containsLink(long chatId, URI link);

    Set<Long> getRegisteredChats();

    List<URI> getRegisteredLinks();

    List<Long> getChatsOfLink(URI link);

    LinkDomain getLinkInformation(URI link);

    void changeDateOfUpdate(URI link, OffsetDateTime newDate);
}
