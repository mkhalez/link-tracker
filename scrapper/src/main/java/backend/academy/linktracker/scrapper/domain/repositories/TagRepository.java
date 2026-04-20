package backend.academy.linktracker.scrapper.domain.repositories;

import backend.academy.linktracker.scrapper.domain.models.LinkDomain;
import java.net.URI;
import java.util.List;

public interface TagRepository {
    void addTags(List<String> tags, URI link, long chatId);

    void removeTagsOfChatLink(URI link, long chatId);

    void removeTagsOfChatLink(URI link, long chatId, List<String> tags);
}
