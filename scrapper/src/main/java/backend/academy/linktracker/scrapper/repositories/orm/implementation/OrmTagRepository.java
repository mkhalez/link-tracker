package backend.academy.linktracker.scrapper.repositories.orm.implementation;

import backend.academy.linktracker.scrapper.domain.jpa.entity.ChatEntity;
import backend.academy.linktracker.scrapper.domain.jpa.entity.LinkEntity;
import backend.academy.linktracker.scrapper.domain.jpa.entity.TagEntity;
import backend.academy.linktracker.scrapper.domain.models.LinkDomain;
import backend.academy.linktracker.scrapper.domain.repositories.TagRepository;
import backend.academy.linktracker.scrapper.repositories.orm.JpaChatRepository;
import backend.academy.linktracker.scrapper.repositories.orm.JpaLinkRepository;
import backend.academy.linktracker.scrapper.repositories.orm.JpaTagRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.AllArgsConstructor;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;

public class OrmTagRepository implements TagRepository {
    private final JpaTagRepository jpaTagRepository;
    private final JpaChatRepository jpaChatRepository;
    private final JpaLinkRepository jpaLinkRepository;
    @PersistenceContext
    private EntityManager entityManager;

    public OrmTagRepository(JpaTagRepository jpaTagRepository, JpaChatRepository jpaChatRepository, JpaLinkRepository jpaLinkRepository) {
        this.jpaTagRepository = jpaTagRepository;
        this.jpaChatRepository = jpaChatRepository;
        this.jpaLinkRepository = jpaLinkRepository;
    }

    @Override
    @Transactional
    public void removeTagsOfChatLink(URI link, long chatId, List<String> tags) {
        jpaTagRepository.removeTagsOfChatLink(chatId, link.toString(), tags);
        entityManager.clear();
    }

    @Override
    @Transactional
    public void addTags(List<String> tags, URI link, long chatId) {
        List<TagEntity> tagEntities = new ArrayList<>();
        for(var tag : tags) {
            LinkEntity linkEntity = jpaLinkRepository.getReferenceByLink(link.toString());
            ChatEntity chatEntity = jpaChatRepository.getReferenceById(chatId);

            TagEntity tagEntity = new TagEntity(null, linkEntity, chatEntity, tag);

            tagEntities.add(tagEntity);
        }

        jpaTagRepository.saveAll(tagEntities);
        entityManager.flush();
        entityManager.clear();
    }

    @Override
    public void removeTagsOfChatLink(URI link, long chatId) {
        jpaTagRepository.removeTagsOfChatLink(link.toString(), chatId);
    }
}
