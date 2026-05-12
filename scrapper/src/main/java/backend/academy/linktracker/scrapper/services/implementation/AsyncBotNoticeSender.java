package backend.academy.linktracker.scrapper.services.implementation;

import backend.academy.linktracker.grpc.bot.FailLinkUpdate;
import backend.academy.linktracker.grpc.bot.LinkUpdate;
import backend.academy.linktracker.infrastructure.avro.FailLinkUpdateAvro;
import backend.academy.linktracker.scrapper.clients.dto.LastUpdate;
import backend.academy.linktracker.scrapper.domain.repositories.SubscriptionRepository;
import backend.academy.linktracker.infrastructure.avro.LinkUpdateAvro;
import backend.academy.linktracker.scrapper.properties.KafkaTopicProperties;
import backend.academy.linktracker.scrapper.properties.RepositoryProperties;
import backend.academy.linktracker.scrapper.services.BotNoticeSender;
import org.springframework.kafka.core.KafkaTemplate;
import java.net.URI;
import java.util.List;

public class AsyncBotNoticeSender extends BotNoticeSender {
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final KafkaTopicProperties kafkaProperties;

    public AsyncBotNoticeSender(KafkaTemplate<String, Object> kafkaTemplate,
                                SubscriptionRepository subscriptionRepository,
                                RepositoryProperties repositoryProperties,
                                KafkaTopicProperties kafkaProperties) {
        super(subscriptionRepository, repositoryProperties);
        this.kafkaTemplate = kafkaTemplate;
        this.kafkaProperties = kafkaProperties;
    }

    @Override
    protected void successRequestToBot(long linkId, URI uri, List<Long> chatIds, LastUpdate lastUpdateActivity) {
        String link = uri.toString();
        String descriptionPreview =
            lastUpdateActivity.getPreviewText() == null ? EMPTY_DESCRIPTION : lastUpdateActivity.getPreviewText();
        LinkUpdateAvro linkUpdate = LinkUpdateAvro.newBuilder()
            .setId(linkId)
            .setUrl(link)
            .setTgChatIds(chatIds)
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
        String link = uri.toString();
        FailLinkUpdateAvro failLinkUpdate = FailLinkUpdateAvro.newBuilder()
            .setId(linkId)
            .setUrl(link)
            .setTgChatIds(chatIds)
            .build();

        kafkaTemplate.send(kafkaProperties.getTopicName(), failLinkUpdate);
    }
}
