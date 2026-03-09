package backend.academy.linktracker.scrapper.handlers.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.net.URI;
import java.util.List;

public record LinkResponse(long id, URI url, List<String> tags) {}
