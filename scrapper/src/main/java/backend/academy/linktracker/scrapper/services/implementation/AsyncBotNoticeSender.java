package backend.academy.linktracker.scrapper.services.implementation;

import backend.academy.linktracker.grpc.bot.LinkUpdate;
import backend.academy.linktracker.scrapper.clients.dto.LastUpdate;
import backend.academy.linktracker.scrapper.domain.repositories.SubscriptionRepository;
import backend.academy.linktracker.scrapper.infrastructure.configuration.KafkaTopicConfig;
import backend.academy.linktracker.scrapper.properties.KafkaProperties;
import backend.academy.linktracker.scrapper.properties.RepositoryProperties;
import backend.academy.linktracker.scrapper.services.BotNoticeSender;
import backend.academy.linktracker.scrapper.services.NoticeSender;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import java.net.URI;
import java.util.List;

public class AsyncBotNoticeSender extends BotNoticeSender {
    private final KafkaTemplate<String, LinkUpdate> kafkaTemplate;
    private final KafkaProperties kafkaProperties;

    public AsyncBotNoticeSender(KafkaTemplate<String, LinkUpdate> kafkaTemplate,
                                SubscriptionRepository subscriptionRepository,
                                RepositoryProperties repositoryProperties,
                                KafkaProperties kafkaProperties) {
        super(subscriptionRepository, repositoryProperties);
        this.kafkaTemplate = kafkaTemplate;
        this.kafkaProperties = kafkaProperties;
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

        kafkaTemplate.send(kafkaProperties.getTopicName(), linkUpdate);
    }

    @Override
    protected void failRequestToBot(long linkId, URI uri, List<Long> chatIds) {

    }
}
