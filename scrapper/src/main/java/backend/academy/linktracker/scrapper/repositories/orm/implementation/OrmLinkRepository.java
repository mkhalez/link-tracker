package backend.academy.linktracker.scrapper.repositories.orm.implementation;

import backend.academy.linktracker.scrapper.domain.jpa.entity.LinkEntity;
import backend.academy.linktracker.scrapper.domain.jpa.entity.SubscriberEntity;
import backend.academy.linktracker.scrapper.domain.jpa.entity.TagEntity;
import backend.academy.linktracker.scrapper.domain.models.LinkDomain;
import backend.academy.linktracker.scrapper.domain.repositories.LinkRepository;
import backend.academy.linktracker.scrapper.dto.LinkBatch;
import backend.academy.linktracker.scrapper.dto.LinkWithUpdateDate;
import backend.academy.linktracker.scrapper.repositories.orm.JpaLinkRepository;
import backend.academy.linktracker.scrapper.repositories.orm.JpaSubscriptionRepository;
import java.net.URI;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@AllArgsConstructor
public class OrmLinkRepository implements LinkRepository {
    private final JpaLinkRepository jpaLinkRepository;
    private final JpaSubscriptionRepository jpaSubscriptionRepository;

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public List<LinkDomain> getLinksOfChat(long chatId) {
        List<SubscriberEntity> subscriberEntities = jpaSubscriptionRepository.findAllLinksOfChat(chatId);

        List<LinkDomain> linkDomains = subscriberEntities.stream()
                .map(this::mapSubscriberEntityToLinkDomain)
                .toList();

        return linkDomains;
    }

    @Override
    @Transactional
    public void changeDateOfUpdate(List<LinkWithUpdateDate> linksWithUpdateDate) {
        Map<String, OffsetDateTime> linkWithDateMap = new HashMap<>();
        linksWithUpdateDate.stream()
                .forEach(linkWithDate -> linkWithDateMap.put(
                        linkWithDate.link().toString(),
                        linkWithDate.dateOfLastUpdate().orElseThrow()));

        List<LinkEntity> linkEntities = jpaLinkRepository.findAllByLinkIn(linkWithDateMap.keySet());
        for (var linkEntity : linkEntities) {
            String link = linkEntity.getLink();
            OffsetDateTime newUpdateDate = linkWithDateMap.get(link);
            linkEntity.setUpdatedDateTime(newUpdateDate);
        }

        jpaLinkRepository.saveAll(linkEntities);
    }

    @Override
    public LinkDomain getLinkInformation(URI link, long chatId) {
        SubscriberEntity subscriberEntity =
                jpaSubscriptionRepository.findByChatEntity_ChatIdAndLinkEntity_Link(chatId, link.toString());

        return mapSubscriberEntityToLinkDomain(subscriberEntity);
    }

    @Override
    public void addLink(URI link, OffsetDateTime dateOfLastUpdate) {

        if (jpaLinkRepository.existsByLink(link.toString())) {
            return;
        }

        LinkEntity linkEntity = new LinkEntity(null, link.toString(), dateOfLastUpdate, new ArrayList<>());

        jpaLinkRepository.save(linkEntity);
    }

    @Override
    public void removeLink(URI link) {
        jpaLinkRepository.deleteLink(link.toString());
    }

    @Override
    public void removeLinks(List<LinkDomain> linkDomains) {
        List<String> links =
                linkDomains.stream().map(LinkDomain::getLink).map(URI::toString).toList();

        jpaLinkRepository.deleteLinks(links);
    }

    @Transactional
    @Override
    public LinkBatch getLinks(int processIdentifier, int limit) {
        Pageable pageable = PageRequest.of(processIdentifier, limit, Sort.by("id"));

        List<LinkEntity> linkEntities = jpaLinkRepository.findAllBy(pageable);

        List<LinkDomain> linksToProcess = linkEntities.stream()
                .map(linkEntity -> new LinkDomain(
                        URI.create(linkEntity.getLink()),
                        maTags(linkEntity),
                        linkEntity.getUpdatedDateTime(),
                        linkEntity.getId()))
                .toList();
        return new LinkBatch(processIdentifier + limit, linksToProcess);
    }

    private List<String> maTags(LinkEntity linkEntity) {
        return linkEntity.getTagEntities().stream().map(TagEntity::getTag).toList();
    }

    private LinkDomain mapSubscriberEntityToLinkDomain(SubscriberEntity entity) {
        long linkId = entity.getLinkEntity().getId();

        URI link = URI.create(entity.getLinkEntity().getLink());

        List<String> tags = entity.getLinkEntity().getTagEntities().stream()
                .map(tagEntity -> tagEntity.getTag())
                .toList();

        OffsetDateTime updatedDateTime = entity.getLinkEntity().getUpdatedDateTime();

        return new LinkDomain(link, tags, updatedDateTime, linkId);
    }
}
