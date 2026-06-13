package backend.academy.linktracker.ai.service;

import backend.academy.linktracker.infrastructure.avro.BatchLinkUpdateAvro;

public interface MessageProcessor {
    BatchLinkUpdateAvro process(BatchLinkUpdateAvro batchLinkUpdateAvro);
}
