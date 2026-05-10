package backend.academy.linktracker.scrapper.services.implementation;

import backend.academy.linktracker.grpc.bot.BotServiceGrpc;
import backend.academy.linktracker.grpc.bot.FailLinkUpdate;
import backend.academy.linktracker.grpc.bot.LinkUpdate;
import backend.academy.linktracker.scrapper.clients.dto.LastUpdate;
import backend.academy.linktracker.scrapper.domain.repositories.SubscriptionRepository;
import backend.academy.linktracker.scrapper.dto.SubscribersBatch;
import backend.academy.linktracker.scrapper.properties.RepositoryProperties;
import backend.academy.linktracker.scrapper.services.BotNoticeSender;
import backend.academy.linktracker.scrapper.services.NoticeSender;
import java.net.URI;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
public class SyncBotNoticeSender extends BotNoticeSender {
    private final BotServiceGrpc.BotServiceBlockingStub botServiceBlockingStub;

    public SyncBotNoticeSender(BotServiceGrpc.BotServiceBlockingStub botServiceBlockingStub,
                               SubscriptionRepository subscriptionRepository,
                               RepositoryProperties repositoryProperties) {

        super(subscriptionRepository, repositoryProperties);
        this.botServiceBlockingStub = botServiceBlockingStub;
    }

    public void sendNoticeAboutSuccessfulOperation(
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

    @Override
    protected void failRequestToBot(long linkId, URI uri, List<Long> chatIds) {
        String link = uri.toString();
        FailLinkUpdate failLinkUpdate = FailLinkUpdate.newBuilder()
                .setId(linkId)
                .setUrl(link)
                .addAllTgChatIds(chatIds)
                .build();

        botServiceBlockingStub.failUpdateLink(failLinkUpdate);
    }

    @Override
    protected void successRequestToBot(long linkId, URI uri, List<Long> chatIds, LastUpdate lastUpdateActivity) {
        String link = uri.toString();
        String descriptionPreview =
                lastUpdateActivity.getPreviewText() == null ? EMPTY_DESCRIPTION : lastUpdateActivity.getPreviewText();
        LinkUpdate linkUpdate = LinkUpdate.newBuilder()
                .setId(linkId)
                .setUrl(link)
                .addAllTgChatIds(chatIds)
                .setTitle(lastUpdateActivity.getTitle())
                .setUserName(lastUpdateActivity.getUserName())
                .setTimeOfCreating(lastUpdateActivity.getCreationDate().toString())
                .setDescriptionPreview(descriptionPreview)
                .setTypeOfIssue(lastUpdateActivity.getType())
                .build();

        botServiceBlockingStub.updateBot(linkUpdate);
    }
}
