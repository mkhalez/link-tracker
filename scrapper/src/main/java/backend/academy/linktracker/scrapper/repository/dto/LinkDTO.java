package backend.academy.linktracker.scrapper.repository.dto;

import java.util.List;

public record LinkDTO(String link, List<String> tags) {}
