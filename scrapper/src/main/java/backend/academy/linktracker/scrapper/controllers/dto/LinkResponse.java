package backend.academy.linktracker.scrapper.controllers.dto;

import java.util.List;
import org.hibernate.validator.constraints.URL;

public record LinkResponse(long id, @URL String url, List<String> tags) {}
