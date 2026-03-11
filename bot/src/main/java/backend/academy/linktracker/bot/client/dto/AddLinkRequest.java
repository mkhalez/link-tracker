package backend.academy.linktracker.bot.client.dto;

import java.net.URI;
import java.util.List;

public record AddLinkRequest(String link, List<String> tags) {}
