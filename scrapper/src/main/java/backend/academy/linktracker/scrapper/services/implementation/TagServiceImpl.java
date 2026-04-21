package backend.academy.linktracker.scrapper.services.implementation;

import backend.academy.linktracker.scrapper.domain.models.LinkDomain;
import backend.academy.linktracker.scrapper.domain.repositories.LinkRepository;
import backend.academy.linktracker.scrapper.domain.repositories.TagRepository;
import backend.academy.linktracker.scrapper.repositories.util.RepositoryUtil;
import backend.academy.linktracker.scrapper.services.TagService;
import java.net.URI;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@AllArgsConstructor
public class TagServiceImpl implements TagService {
    private final TagRepository tagRepository;
    private final LinkRepository linkRepository;
    private final RepositoryUtil repositoryUtil;

    @Override
    @Transactional
    public LinkDomain getTags(long chatId, URI link) {
        repositoryUtil.checkChatExisting(chatId);
        repositoryUtil.checkSubscriptionExisting(chatId, link);

        return linkRepository.getLinkInformation(link, chatId);
    }

    @Override
    @Transactional
    public LinkDomain addTags(long chatId, URI link, List<String> tags) {
        repositoryUtil.checkChatExisting(chatId);
        repositoryUtil.checkSubscriptionExisting(chatId, link);

        LinkDomain linkDomain = linkRepository.getLinkInformation(link, chatId);
        Set<String> currentTags = new HashSet<>(linkDomain.getTags());
        List<String> tagsToAdd = new ArrayList<>();

        for (var tag : tags) {
            if (!currentTags.contains(tag)) tagsToAdd.add(tag);
        }

        if (!tagsToAdd.isEmpty()) {
            tagRepository.addTags(tagsToAdd, link, chatId);
        }

        return linkRepository.getLinkInformation(link, chatId);
    }

    @Override
    @Transactional
    public LinkDomain removeTags(long chatId, URI link, List<String> tags) {
        repositoryUtil.checkChatExisting(chatId);
        repositoryUtil.checkSubscriptionExisting(chatId, link);

        LinkDomain linkDomain = linkRepository.getLinkInformation(link, chatId);
        Set<String> currentTags = new HashSet<>(linkDomain.getTags());
        List<String> tagsToDelete = new ArrayList<>();

        for (var tag : tags) {
            if (currentTags.contains(tag)) tagsToDelete.add(tag);
        }

        if (!tagsToDelete.isEmpty()) {
            tagRepository.removeTagsOfChatLink(link, chatId, tagsToDelete);
        }

        return linkRepository.getLinkInformation(link, chatId);
    }
}
