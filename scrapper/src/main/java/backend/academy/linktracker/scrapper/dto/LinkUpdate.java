package backend.academy.linktracker.scrapper.dto;

import jakarta.validation.constraints.Positive;
import java.util.List;
import org.hibernate.validator.constraints.URL;

public record LinkUpdate(@Positive long id, @URL String url, String description, List<Long> tgChatIds) {}
