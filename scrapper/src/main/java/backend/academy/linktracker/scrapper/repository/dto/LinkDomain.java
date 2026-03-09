package backend.academy.linktracker.scrapper.repository.dto;

import java.util.List;

public record LinkDomain(String link, List<String> tags) {}
