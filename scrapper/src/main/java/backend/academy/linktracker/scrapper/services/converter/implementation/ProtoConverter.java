package backend.academy.linktracker.scrapper.services.converter.implementation;

import backend.academy.linktracker.grpc.bot.BatchLinkUpdate;
import backend.academy.linktracker.grpc.bot.BotServiceGrpc;
import backend.academy.linktracker.grpc.bot.FailLinkUpdate;
import backend.academy.linktracker.grpc.bot.LinkUpdate;
import backend.academy.linktracker.scrapper.clients.dto.LastUpdate;
import backend.academy.linktracker.scrapper.domain.repositories.SubscriptionRepository;
import backend.academy.linktracker.scrapper.properties.RepositoryProperties;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import backend.academy.linktracker.scrapper.services.converter.ConverterToByte;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class ProtoConverter implements ConverterToByte {
    private static final String EMPTY_DESCRIPTION = "отсутсвует";

    @Override
    public byte[] getByteOfSuccessMessage(long linkId, URI uri, List<Long> chatIds, List<? extends LastUpdate> lastUpdateActivity) {
        String link = uri.toString();

        List<LinkUpdate> linkUpdates = new ArrayList<>();

        for(var updateActivity : lastUpdateActivity) {
            LinkUpdate linkUpdate = LinkUpdate.newBuilder()
                .setTitle(updateActivity.getTitle())
                .setUserName(updateActivity.getUserName())
                .setTimeOfCreating(updateActivity.getCreationDate().toString())
                .setDescriptionPreview(updateActivity.getPreviewText())
                .setTypeOfEvent(updateActivity.getType())
                .build();

            linkUpdates.add(linkUpdate);
        }

        BatchLinkUpdate batchLinkUpdate = BatchLinkUpdate.newBuilder()
            .setId(linkId)
            .setUrl(uri.toString())
            .addAllTgChatIds(chatIds)
            .addAllUpdates(linkUpdates)
            .build();

        return batchLinkUpdate.toByteArray();
    }

    @Override
    public byte[] getByteOfFailMessage(long linkId, URI uri, List<Long> chatIds) {
        String link = uri.toString();
        FailLinkUpdate failLinkUpdate = FailLinkUpdate.newBuilder()
            .setId(linkId)
            .setUrl(link)
            .addAllTgChatIds(chatIds)
            .build();

        return failLinkUpdate.toByteArray();
    }

}
