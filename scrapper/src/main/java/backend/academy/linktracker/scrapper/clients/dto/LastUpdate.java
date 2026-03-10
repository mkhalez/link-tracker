package backend.academy.linktracker.scrapper.clients.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.OffsetDateTime;

public record LastUpdate(@JsonProperty("updated_at")
                         OffsetDateTime dateOfLastUpdate) {}
