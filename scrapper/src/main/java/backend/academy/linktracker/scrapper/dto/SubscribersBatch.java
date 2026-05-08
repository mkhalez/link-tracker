package backend.academy.linktracker.scrapper.dto;

import java.util.List;

public record SubscribersBatch(List<Long> chatIds, int lastProcessIdentifier) {}
