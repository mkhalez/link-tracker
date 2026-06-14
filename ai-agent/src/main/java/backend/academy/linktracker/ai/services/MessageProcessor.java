package backend.academy.linktracker.ai.services;

import backend.academy.linktracker.infrastructure.avro.BatchLinkUpdateAvro;

public interface MessageProcessor {
    BatchLinkUpdateAvro process(BatchLinkUpdateAvro batchLinkUpdateAvro);
}
