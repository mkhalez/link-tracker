package backend.academy.linktracker.scrapper.dto;

import java.net.URI;
import java.util.List;
import java.util.Map;

public record SubscribersBatch(
    List<Long> chatIds,

    int lastProcessIdentifier) {}
