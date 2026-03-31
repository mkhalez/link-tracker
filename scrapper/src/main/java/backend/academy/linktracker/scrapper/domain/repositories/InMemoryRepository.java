package backend.academy.linktracker.scrapper.domain.repositories;

import backend.academy.linktracker.scrapper.domain.models.LinkDomain;
import java.net.URI;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Set;

public interface InMemoryRepository extends ChatRepository, LinkRepository, SubscriptionRepository {}
