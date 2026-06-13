package backend.academy.linktracker.ai.service.implementation;

import backend.academy.linktracker.ai.properties.SummarizationProperties;
import backend.academy.linktracker.ai.service.MessageProcessor;
import backend.academy.linktracker.infrastructure.avro.BatchLinkUpdateAvro;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class Summarizator implements MessageProcessor {
    private final SummarizationProperties properties;

    public Summarizator(SummarizationProperties properties) {
        this.properties = properties;
    }

    @Override
    public BatchLinkUpdateAvro process(BatchLinkUpdateAvro batchLinkUpdateAvro) {
        return null;
    }
}
