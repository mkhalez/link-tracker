package backend.academy.linktracker.scrapper.services.converter.implementation;

import backend.academy.linktracker.infrastructure.avro.BatchLinkUpdateAvro;
import backend.academy.linktracker.infrastructure.avro.FailLinkUpdateAvro;
import backend.academy.linktracker.infrastructure.avro.LinkUpdateAvro;
import backend.academy.linktracker.scrapper.clients.dto.LastUpdate;
import backend.academy.linktracker.scrapper.properties.KafkaTopicProperties;
import backend.academy.linktracker.scrapper.services.converter.ConverterToByte;
import io.confluent.kafka.serializers.KafkaAvroSerializer;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
public class AvroConverter implements ConverterToByte {
    private static final String EMPTY_DESCRIPTION = "отсутсвует";
    private final KafkaAvroSerializer serializer;
    private final KafkaTopicProperties kafkaTopicProperties;

    @Override
    public byte[] getByteOfSuccessMessage(
            long linkId, URI uri, List<Long> chatIds, List<? extends LastUpdate> lastUpdateActivityList) {

        List<LinkUpdateAvro> linkUpdates = new ArrayList<>();

        for (var lastActivity : lastUpdateActivityList) {
            LinkUpdateAvro linkUpdateAvro = LinkUpdateAvro.newBuilder()
                    .setTitle(lastActivity.getTitle())
                    .setUserName(lastActivity.getUserName())
                    .setTimeOfCreating(lastActivity.getCreationDate().toString())
                    .setDescriptionPreview(lastActivity.getPreviewText())
                    .setTypeOfEvent(lastActivity.getType())
                    .build();

            linkUpdates.add(linkUpdateAvro);
        }

        BatchLinkUpdateAvro batchLinkUpdateAvro = BatchLinkUpdateAvro.newBuilder()
                .setId(linkId)
                .setUrl(uri.toString())
                .setTgChatIds(chatIds)
                .setUpdates(linkUpdates)
                .build();

        return serializer.serialize(kafkaTopicProperties.getTopicName(), batchLinkUpdateAvro);
    }

    @Override
    public byte[] getByteOfFailMessage(long linkId, URI uri, List<Long> chatIds) {
        String link = uri.toString();
        FailLinkUpdateAvro failLinkUpdate = FailLinkUpdateAvro.newBuilder()
                .setId(linkId)
                .setUrl(link)
                .setTgChatIds(chatIds)
                .build();

        return serializer.serialize(kafkaTopicProperties.getTopicName(), failLinkUpdate);
    }
}
