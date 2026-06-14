package backend.academy.linktracker.ai.services.implementation;

import backend.academy.linktracker.ai.properties.FilteringProperties;
import backend.academy.linktracker.ai.services.MessageProcessor;
import backend.academy.linktracker.infrastructure.avro.BatchLinkUpdateAvro;
import backend.academy.linktracker.infrastructure.avro.LinkUpdateAvro;
import java.util.Arrays;
import java.util.Collections;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class Filter implements MessageProcessor {
    private final MessageProcessor summarizator;
    private final FilteringProperties properties;

    public Filter(@Qualifier("summarizator") MessageProcessor summarizator, FilteringProperties properties) {
        this.summarizator = summarizator;
        this.properties = properties;
    }

    @Override
    public BatchLinkUpdateAvro process(BatchLinkUpdateAvro batchLinkUpdateAvro) {
        var filteredUpdates = batchLinkUpdateAvro.getUpdates().stream()
                .filter(this::checkNotHavingStopWords)
                .filter(this::isNotExcludedAuthor)
                .filter(this::hasValidLength)
                .toList();

        batchLinkUpdateAvro.setUpdates(filteredUpdates);

        log.atInfo()
                .addKeyValue("event", "filtering")
                .addKeyValue("batch link update id", batchLinkUpdateAvro.getId())
                .log();

        return batchLinkUpdateAvro.getUpdates().isEmpty()
                ? batchLinkUpdateAvro
                : summarizator.process(batchLinkUpdateAvro);
    }

    private boolean checkNotHavingStopWords(LinkUpdateAvro linkUpdateAvro) {
        Set<String> stopWords = properties.getStopWords();

        Set<String> wordsOfDescription = Arrays.stream(
                        linkUpdateAvro.getDescriptionPreview().toLowerCase().split("[^\\p{L}\\p{N}]+"))
                .collect(Collectors.toSet());

        return Collections.disjoint(stopWords, wordsOfDescription);
    }

    private boolean isNotExcludedAuthor(LinkUpdateAvro linkUpdateAvro) {
        return !properties.getExcludedAuthors().contains(linkUpdateAvro.getUserName());
    }

    private boolean hasValidLength(LinkUpdateAvro linkUpdateAvro) {
        return properties.getMinLength()
                <= linkUpdateAvro.getDescriptionPreview().length();
    }
}
