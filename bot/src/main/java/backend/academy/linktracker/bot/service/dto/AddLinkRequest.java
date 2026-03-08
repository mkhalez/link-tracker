package backend.academy.linktracker.bot.service.dto;

import java.net.URI;
import java.util.List;

public record AddLinkRequest(URI link, List<String> tags) {}
