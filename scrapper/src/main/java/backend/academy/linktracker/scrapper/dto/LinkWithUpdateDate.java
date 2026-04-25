package backend.academy.linktracker.scrapper.dto;

import java.time.OffsetDateTime;
import java.util.Optional;

public record LinkWithUpdateDate(String link, Optional<OffsetDateTime> dateOfLastUpdate) {}
