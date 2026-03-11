package backend.academy.linktracker.scrapper.clients.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.OffsetDateTime;

public record LastUpdateStackOverflowItem(
    @JsonProperty("last_activity_date")OffsetDateTime dateOfdLastUpdate
    ) {}
