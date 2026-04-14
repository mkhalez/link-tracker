package backend.academy.linktracker.scrapper.dto;

import backend.academy.linktracker.scrapper.domain.models.LinkDomain;
import java.util.List;

public record LinkBatch(int lastProcessIdentifier, List<LinkDomain> linksToPrecess) {}
