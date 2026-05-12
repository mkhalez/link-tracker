package backend.academy.linktracker.scrapper.services;

import backend.academy.linktracker.grpc.bot.BotServiceGrpc;
import backend.academy.linktracker.grpc.bot.FailLinkUpdate;
import backend.academy.linktracker.grpc.bot.LinkUpdate;
import backend.academy.linktracker.scrapper.clients.dto.LastUpdate;
import backend.academy.linktracker.scrapper.domain.repositories.SubscriptionRepository;
import backend.academy.linktracker.scrapper.dto.SubscribersBatch;
import backend.academy.linktracker.scrapper.properties.RepositoryProperties;
import backend.academy.linktracker.scrapper.services.NoticeSender;
import java.net.URI;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
public abstract class BotNoticeSender implements NoticeSender {
    protected static final String EMPTY_DESCRIPTION = "отсутсвует";
    protected static final int START_VALUE_OF_PROCESS_IDENTIFIER = 0;

    protected final SubscriptionRepository subscriptionRepository;
    protected final RepositoryProperties repositoryProperties;

    public BotNoticeSender(
        SubscriptionRepository subscriptionRepository,
        RepositoryProperties repositoryProperties) {
        this.subscriptionRepository = subscriptionRepository;
        this.repositoryProperties = repositoryProperties;
    }

    protected abstract void failRequestToBot(long linkId, URI uri, List<Long> chatIds);

    protected abstract void successRequestToBot(long linkId, URI uri, List<Long> chatIds, LastUpdate lastUpdateActivity);

    @Override
    public void sendNoticeAboutOperation(
        long linkId, URI uri, LastUpdate lastUpdateResourceActivity, boolean isSuccessful) {
        int lastProcessIdentifier = START_VALUE_OF_PROCESS_IDENTIFIER;

        int count = 0;
        while (count < repositoryProperties.maxPageNumber()) {
            SubscribersBatch subscribersBatch = subscriptionRepository.getSubscribersOfLink(
                lastProcessIdentifier, repositoryProperties.chatsLimit(), linkId);

            List<Long> chatsIdToNotice = subscribersBatch.chatIds();
            lastProcessIdentifier = subscribersBatch.lastProcessIdentifier();

            if (chatsIdToNotice.isEmpty()) return;

            if (isSuccessful) {
                successRequestToBot(linkId, uri, chatsIdToNotice, lastUpdateResourceActivity);
            } else {
                failRequestToBot(linkId, uri, chatsIdToNotice);
            }

            log.atInfo()
                .addKeyValue("action", "request to bot")
                .addKeyValue("link", uri.toString())
                .log();

            count++;
        }
    }
}

