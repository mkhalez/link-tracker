package backend.academy.linktracker.scrapper.clients.dto;

import org.hibernate.validator.constraints.URL;
import java.util.List;

public record LinkUpdate(long id, @URL String url, String description, List<Long> chatIds) {}
