package backend.academy.linktracker.scrapper.repositories.orm.implementation;

import backend.academy.linktracker.scrapper.domain.jpa.entity.ChatEntity;
import backend.academy.linktracker.scrapper.domain.jpa.entity.LinkEntity;
import backend.academy.linktracker.scrapper.domain.jpa.entity.TagEntity;
import backend.academy.linktracker.scrapper.domain.models.LinkDomain;
import backend.academy.linktracker.scrapper.domain.repositories.TagRepository;
import backend.academy.linktracker.scrapper.repositories.orm.JpaChatRepository;
import backend.academy.linktracker.scrapper.repositories.orm.JpaLinkRepository;
import backend.academy.linktracker.scrapper.repositories.orm.JpaTagRepository;
import lombok.AllArgsConstructor;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;

@AllArgsConstructor
public class OrmTagRepository implements TagRepository {
    private final JpaTagRepository jpaTagRepository;
    private final JpaChatRepository jpaChatRepository;
    private final JpaLinkRepository jpaLinkRepository;

    @Override
    public void addTags(List<String> tags, URI link, long chatId) {
        List<TagEntity> tagEntities = new ArrayList<>();
        for(var tag : tags) {
            LinkEntity linkEntity = jpaLinkRepository.getReferenceByLink(link.toString());
            ChatEntity chatEntity = jpaChatRepository.getReferenceById(chatId);

            TagEntity tagEntity = new TagEntity(null, linkEntity, chatEntity, tag);

            tagEntities.add(tagEntity);
        }

        jpaTagRepository.saveAll(tagEntities);
    }

    @Override
    public void removeTagsOfChatLink(URI link, long chatId) {
        jpaTagRepository.removeTagsOfChatLink(link.toString(), chatId);
    }

    @Override
    public void removeTagsOfChatLinks(List<LinkDomain> links, long chatId) {
        List<String> linksStr = links.stream()
            .map(LinkDomain::getLink)
                .map(URI::toString)
                    .toList();

        jpaTagRepository.removeTagsOfChatLinks(linksStr, chatId);
    }
}
