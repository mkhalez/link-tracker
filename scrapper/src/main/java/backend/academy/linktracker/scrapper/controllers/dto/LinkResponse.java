package backend.academy.linktracker.scrapper.controllers.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.hibernate.validator.constraints.URL;
import java.net.URI;
import java.util.List;

public record LinkResponse(long id, @URL String url, List<String> tags) {}
