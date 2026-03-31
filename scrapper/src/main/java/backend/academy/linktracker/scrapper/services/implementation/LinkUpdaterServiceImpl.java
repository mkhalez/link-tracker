package backend.academy.linktracker.scrapper.services.implementation;

import backend.academy.linktracker.scrapper.clients.GitHubClient;
import backend.academy.linktracker.scrapper.clients.StackOverflowClient;
import backend.academy.linktracker.scrapper.domain.models.LinkDomain;
import backend.academy.linktracker.scrapper.domain.repositories.InMemoryRepository;
import backend.academy.linktracker.scrapper.openapi.client.api.BotClientApi;
import backend.academy.linktracker.scrapper.openapi.client.model.ApiErrorResponse;
import backend.academy.linktracker.scrapper.openapi.client.model.LinkUpdate;
import backend.academy.linktracker.scrapper.services.LinkUpdaterService;
import java.net.URI;
import java.time.OffsetDateTime;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;

@Service
@Slf4j
public class LinkUpdaterServiceImpl implements LinkUpdaterService {
    private final InMemoryRepository repository;
    private final GitHubClient gitHubClient;
    private final StackOverflowClient stackOverflowClient;
    private final BotClientApi botClient;

    private static final Pattern githubPatter = Pattern.compile("github\\.com/(?<owner>[^/]+)/(?<repo>[^/]+)");
    private static final Pattern stackoverflowPattern = Pattern.compile("stackoverflow\\.com/questions/(?<id>[^/]+)");
    private static final String UPDATE_BY_LINK = "Обновление по ссылке: ";

    public LinkUpdaterServiceImpl(
            InMemoryRepository repository,
            GitHubClient gitHubClient,
            BotClientApi botClient,
            StackOverflowClient stackOverflowClient) {
        this.repository = repository;
        this.gitHubClient = gitHubClient;
        this.botClient = botClient;
        this.stackOverflowClient = stackOverflowClient;
    }

    @Override
    public void update() {
        repository.getRegisteredLinks().forEach(this::processUri);
    }

    private void processUri(URI uri) {
        String link = uri.toString();
        requestToGitHubLink(link);
        log.atInfo()
                .addKeyValue("action", "requestToGitHubLink")
                .addKeyValue("link", link)
                .log();

        requestToStackoverflowLink(link);
        log.atInfo()
                .addKeyValue("action", "requestToStackoverflowLink")
                .addKeyValue("link", link)
                .log();
    }

    private void requestToStackoverflowLink(String link) {
        Matcher mather = stackoverflowPattern.matcher(link);
        if (mather.find()) {
            try {
                String id = mather.group("id");

                OffsetDateTime lastUpdateResource =
                        stackOverflowClient.getLastUpdate(id).items().getFirst().dateOfdLastUpdate();
                LinkDomain linkDomain = repository.getLinkInformation(new URI(link));
                System.out.println("stackoverflow: " + link + ": " + lastUpdateResource);

                if (linkDomain.getUpdatedDateTime().isBefore(lastUpdateResource)) {
                    requestToBot(linkDomain, lastUpdateResource);
                }
            } catch (Exception e) {
                log.atError()
                        .addKeyValue("action", "try to get response from github")
                        .addKeyValue("link", link)
                        .log();
                e.printStackTrace();
            }
        }
    }

    private void requestToGitHubLink(String link) {
        Matcher matcher = githubPatter.matcher(link);
        if (matcher.find()) {
            try {
                String owner = matcher.group("owner");
                String repo = matcher.group("repo");

                OffsetDateTime lastUpdateResource =
                        gitHubClient.getLastUpdate(owner, repo).dateOfLastUpdate();
                LinkDomain linkDomain = repository.getLinkInformation(new URI(link));

                System.out.println("github: " + link + ": " + lastUpdateResource);
                if (linkDomain.getUpdatedDateTime().isBefore(lastUpdateResource)) {
                    requestToBot(linkDomain, lastUpdateResource);
                }
            } catch (Exception e) {
                log.atError()
                        .addKeyValue("action", "try to get response from stackoverflow")
                        .addKeyValue("link", link)
                        .log();
                e.printStackTrace();
            }
        }
    }

    private void requestToBot(LinkDomain linkDomain, OffsetDateTime lastUpdateResource) {
        try {
            LinkUpdate linkUpdate = new LinkUpdate(
                    linkDomain.getId(),
                    linkDomain.getLink(),
                    UPDATE_BY_LINK + linkDomain.getLink(),
                    repository.getChatsOfLink(linkDomain.getLink()));

            repository.changeDateOfUpdate(linkDomain.getLink(), lastUpdateResource);
            botClient.postUpdateToBot(linkUpdate);
        } catch (HttpClientErrorException e) {
            ApiErrorResponse apiErrorResponse = e.getResponseBodyAs(ApiErrorResponse.class);
            log.atError()
                    .addKeyValue("action", "update request to bot from scrapper")
                    .addKeyValue("description", apiErrorResponse.getDescription())
                    .addKeyValue("status code", apiErrorResponse.getCode())
                    .addKeyValue("exception name", apiErrorResponse.getExceptionName())
                    .addKeyValue("stacktrace", apiErrorResponse.getStacktrace())
                    .log();
            e.printStackTrace();
        }
    }
}
