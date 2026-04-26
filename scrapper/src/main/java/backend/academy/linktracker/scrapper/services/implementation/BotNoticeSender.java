package backend.academy.linktracker.scrapper.services.implementation;

import backend.academy.linktracker.grpc.bot.BotServiceGrpc;
import backend.academy.linktracker.grpc.bot.FailLinkUpdate;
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
    public void sendNoticeAboutSuccessfulOperation(long linkId, URI uri, LastUpdate lastUpdateResourceActivity, boolean isSuccessful) {
        int lastProcessIdentifier = START_VALUE_OF_PROCESS_IDENTIFIER;

        while (true) {
            SubscribersBatch subscribersBatch = subscriptionRepository.getSubscribersOfLink(
                lastProcessIdentifier, repositoryProperties.chatsLimit(), linkId);

            List<Long> chatsIdToNotice = subscribersBatch.chatIds();
            lastProcessIdentifier = subscribersBatch.lastProcessIdentifier();

            if (chatsIdToNotice.isEmpty()) return;

            if(isSuccessful) {
                successRequestToBot(linkId, uri, chatsIdToNotice, lastUpdateResourceActivity);
            } else {
                failRequestToBot(linkId, uri, chatsIdToNotice);
            }

            log.atInfo()
                .addKeyValue("action", "request to bot")
                .addKeyValue("link", uri.toString())
                .log();
        }
    }

    private void failRequestToBot(long linkId,
                                  URI uri,
                                  List<Long> chatIds) {
        String link = uri.toString();
        FailLinkUpdate failLinkUpdate = FailLinkUpdate.newBuilder()
                .setId(linkId)
                    .setUrl(link)
                        .addAllTgChatIds(chatIds)
                            .build();


        botServiceBlockingStub.failUpdateLink(failLinkUpdate);
    }

    private void successRequestToBot(long linkId,
                              URI uri,
                              List<Long> chatIds,
                              LastUpdate lastUpdateActivity) {
        String link = uri.toString();
        String descriptionPreview = lastUpdateActivity.getPreviewText() == null ? EMPTY_DESCRIPTION : lastUpdateActivity.getPreviewText();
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
