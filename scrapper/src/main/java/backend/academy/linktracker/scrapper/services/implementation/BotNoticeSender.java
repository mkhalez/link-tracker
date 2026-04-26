package backend.academy.linktracker.scrapper.services.implementation;

import backend.academy.linktracker.grpc.bot.BotServiceGrpc;
import backend.academy.linktracker.grpc.bot.LinkUpdate;
import backend.academy.linktracker.scrapper.clients.dto.LastUpdate;
import backend.academy.linktracker.scrapper.domain.repositories.SubscriptionRepository;
import backend.academy.linktracker.scrapper.dto.SubscribersBatch;
import backend.academy.linktracker.scrapper.properties.RepositoryProperties;
import backend.academy.linktracker.scrapper.services.NoticeSender;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.net.URI;
import java.util.List;

@Slf4j
@Service
public class BotNoticeSender implements NoticeSender {
    private static final String EMPTY_DESCRIPTION = "отсутсвует";
    private static final int START_VALUE_OF_PROCESS_IDENTIFIER = 0;

    private final BotServiceGrpc.BotServiceBlockingStub botServiceBlockingStub;
    private final SubscriptionRepository subscriptionRepository;
    private final RepositoryProperties repositoryProperties;

    public BotNoticeSender(BotServiceGrpc.BotServiceBlockingStub botServiceBlockingStub,
                           SubscriptionRepository subscriptionRepository,
                           RepositoryProperties repositoryProperties) {
        this.botServiceBlockingStub = botServiceBlockingStub;
        this.subscriptionRepository = subscriptionRepository;
        this.repositoryProperties = repositoryProperties;
    }

    @Override
    public void sendNotice(long linkId, URI uri, LastUpdate lastUpdateGitHubActivity) {
        int lastProcessIdentifier = START_VALUE_OF_PROCESS_IDENTIFIER;

        while (true) {
            SubscribersBatch subscribersBatch = subscriptionRepository.getSubscribersOfLink(
                lastProcessIdentifier, repositoryProperties.chatsLimit(), linkId);

            List<Long> chatsIdToNotice = subscribersBatch.chatIds();
            lastProcessIdentifier = subscribersBatch.lastProcessIdentifier();

            if (chatsIdToNotice.isEmpty()) return;

            requestToBot(linkId, uri, chatsIdToNotice, lastUpdateGitHubActivity);

            log.atInfo()
                .addKeyValue("action", "request to bot")
                .addKeyValue("link", uri.toString())
                .log();
        }
    }

    private void requestToBot(long link_id,
                              URI uri,
                              List<Long> chatIds,
                              LastUpdate lastUpdateActivity) {
        String link = uri.toString();
        String descriptionPreview = lastUpdateActivity.getPreviewText() == null ? EMPTY_DESCRIPTION : lastUpdateActivity.getPreviewText();
        LinkUpdate linkUpdate = LinkUpdate.newBuilder()
            .setId(link_id)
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
