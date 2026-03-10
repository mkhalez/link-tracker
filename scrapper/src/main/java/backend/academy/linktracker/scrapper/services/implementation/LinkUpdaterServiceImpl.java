package backend.academy.linktracker.scrapper.services.implementation;

import backend.academy.linktracker.scrapper.clients.BotClient;
import backend.academy.linktracker.scrapper.clients.GitHubClient;
import backend.academy.linktracker.scrapper.clients.dto.LastUpdate;
import backend.academy.linktracker.scrapper.clients.dto.LinkUpdate;
import backend.academy.linktracker.scrapper.controllers.dto.ApiErrorResponse;
import backend.academy.linktracker.scrapper.domain.models.LinkDomain;
import backend.academy.linktracker.scrapper.domain.repositories.IRepository;
import backend.academy.linktracker.scrapper.properties.BotProperties;
import backend.academy.linktracker.scrapper.services.ILinkUpdaterService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientResponseException;
import java.time.OffsetDateTime;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@AllArgsConstructor
@Slf4j
public class LinkUpdaterServiceImpl implements ILinkUpdaterService {
    private final IRepository repository;
    private final GitHubClient gitHubClient;
    private final BotClient botClient;
    private final BotProperties properties;
    private static final Pattern githubPatter = Pattern.compile("github\\.com/(?<owner>[^/]+)/(?<repo>[^/]+)");
    @Override
    public void update() {
        repository.getRegisteredLinks().forEach(
            this::processLink
        );
    }

    private void processLink(String link) {
        Matcher matcher = githubPatter.matcher(link);
        if(matcher.find()) {
            String owner = matcher.group("owner");
            String repo = matcher.group("repo");
            LastUpdate lastUpdate = gitHubClient.getLastUpdate(owner, repo);
            LinkDomain linkDomain = repository.getLinkInformation(link);

            if(linkDomain.getDateTime().isBefore(lastUpdate.dateOfLastUpdate())) {
                LinkUpdate linkUpdate = new LinkUpdate(linkDomain.getId(),
                    linkDomain.getLink(), properties.getDescription(), repository.getChatsOfLink(link));

                requestToBot(linkUpdate);
                linkDomain.setDateTime(OffsetDateTime.now());
            }
        }
    }

    private void requestToBot(LinkUpdate linkUpdate) {
        try {
            botClient.postUpdateToBot(linkUpdate);
        } catch (RestClientResponseException e) {
            ApiErrorResponse botError = e.getResponseBodyAs(ApiErrorResponse.class);
        }
    }
}
