package backend.academy.linktracker.scrapper.dto;

import java.net.URI;
import java.time.OffsetDateTime;
public record LinkWithUpdateDate(
    URI link,
    OffsetDateTime dateOfLastUpdate) {}
