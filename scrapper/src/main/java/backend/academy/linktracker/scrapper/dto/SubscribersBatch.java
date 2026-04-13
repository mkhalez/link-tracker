package backend.academy.linktracker.scrapper.dto;

import java.net.URI;
import java.util.Map;

public record SubscribersBatch(
    Map<URI, LinkSubscriptionWithLastDateOfUpdate> subscriptionWithLastDateOfUpdateMap,

    int lastProcessIdentifier) {}
