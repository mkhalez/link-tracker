package backend.academy.linktracker.scrapper.dto;

import java.time.OffsetDateTime;

public record LinkWithUpdateDate(String link, OffsetDateTime dateOfLastUpdate) {}
