package backend.academy.linktracker.scrapper.services;

import backend.academy.linktracker.scrapper.domain.models.LinkDomain;
import java.net.URI;
import java.util.List;

public interface TagService {
    LinkDomain getTags(long chatId, URI link);

    LinkDomain addTags(long chatId, URI link, List<String> tags);

    LinkDomain removeTags(long chatId, URI link, List<String> tags);
}
