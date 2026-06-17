package backend.academy.linktracker.scrapper.services.implementation;

import backend.academy.linktracker.scrapper.clients.dto.LastUpdate;
import backend.academy.linktracker.scrapper.domain.repositories.LinkRepository;
import backend.academy.linktracker.scrapper.domain.repositories.NotificationEventRepository;
import backend.academy.linktracker.scrapper.domain.repositories.SubscriptionRepository;
import backend.academy.linktracker.scrapper.dto.LinkWithUpdateDate;
import backend.academy.linktracker.scrapper.dto.SubscribersBatch;
import backend.academy.linktracker.scrapper.properties.NotificationEventProperties;
import backend.academy.linktracker.scrapper.properties.RepositoryProperties;
import backend.academy.linktracker.scrapper.services.NoticeSender;
import backend.academy.linktracker.scrapper.services.converter.ConverterToByte;
import java.net.URI;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class BotNoticeSender implements NoticeSender {
    private final SubscriptionRepository subscriptionRepository;
    private final RepositoryProperties repositoryProperties;
    private final LinkRepository linkRepository;
    private final NotificationEventRepository notificationEventRepository;
    private static final int START_VALUE_OF_PROCESS_IDENTIFIER = 0;
    private final ConverterToByte converterToBytes;
    private final NotificationEventProperties notificationEventProperties;

    public BotNoticeSender(
            SubscriptionRepository subscriptionRepository,
            RepositoryProperties repositoryProperties,
            LinkRepository linkRepository,
            NotificationEventRepository notificationEventRepository,
            @Qualifier("protoConverter") ConverterToByte converterToBytes,
            NotificationEventProperties notificationEventProperties) {
        this.subscriptionRepository = subscriptionRepository;
        this.repositoryProperties = repositoryProperties;
        this.linkRepository = linkRepository;
        this.notificationEventRepository = notificationEventRepository;
        this.converterToBytes = converterToBytes;
        this.notificationEventProperties = notificationEventProperties;
    }

    @Override
    @Transactional
    public void sendNoticeAboutOperation(
            long linkId, URI uri, List<? extends LastUpdate> lastUpdateResourceActivity, boolean isSuccessful) {
        int lastProcessIdentifier = START_VALUE_OF_PROCESS_IDENTIFIER;

        int count = 0;

        String messageStatus = null;
        while (count < repositoryProperties.maxPageNumber()) {
            SubscribersBatch subscribersBatch = subscriptionRepository.getSubscribersOfLink(
                    lastProcessIdentifier, repositoryProperties.chatsLimit(), linkId);

            List<Long> chatsIdToNotice = subscribersBatch.chatIds();
            lastProcessIdentifier = subscribersBatch.lastProcessIdentifier();

            if (chatsIdToNotice.isEmpty()) break;

            byte[] message;
            if (isSuccessful) {
                message = converterToBytes.getByteOfSuccessMessage(
                        linkId, uri, chatsIdToNotice, lastUpdateResourceActivity);
                messageStatus = notificationEventProperties.getSuccessMessageType();
            } else {
                message = converterToBytes.getByteOfFailMessage(linkId, uri, chatsIdToNotice);
                messageStatus = notificationEventProperties.getFailMessageType();
            }

            notificationEventRepository.saveEvent(message, uri.toString(), messageStatus);

            log.atInfo()
                    .addKeyValue("action", "save notification event")
                    .addKeyValue("link", uri.toString())
                    .log();

            count++;
        }

        if (isSuccessful) {
            int lastIndex = lastUpdateResourceActivity.size() - 1;
            LinkWithUpdateDate linkWithUpdateDate = new LinkWithUpdateDate(
                    uri.toString(), lastUpdateResourceActivity.get(lastIndex).getCreationDate());

            linkRepository.changeDateOfUpdate(linkWithUpdateDate);

            log.atInfo()
                    .addKeyValue("action", "change update date of link")
                    .addKeyValue("link", uri.toString())
                    .log();
        }
    }
}
