package backend.academy.linktracker.scrapper.services.implementation;

import backend.academy.linktracker.scrapper.clients.GitHubClient;
import backend.academy.linktracker.scrapper.clients.StackOverflowClient;
import backend.academy.linktracker.scrapper.domain.models.LinkDomain;
import backend.academy.linktracker.scrapper.domain.repositories.LinkRepository;
import backend.academy.linktracker.scrapper.domain.repositories.SubscriptionRepository;
import backend.academy.linktracker.scrapper.dto.LinkBatch;
import backend.academy.linktracker.scrapper.dto.LinkSubscriptionWithLastDateOfUpdate;
import backend.academy.linktracker.scrapper.dto.LinkWithUpdateDate;
import backend.academy.linktracker.scrapper.dto.SubscribersBatch;
import backend.academy.linktracker.scrapper.openapi.client.api.BotClientApi;
import backend.academy.linktracker.scrapper.openapi.client.model.ApiErrorResponse;
import backend.academy.linktracker.scrapper.openapi.client.model.LinkUpdate;
import backend.academy.linktracker.scrapper.repositories.configuration.RepositoryProperties;
import backend.academy.linktracker.scrapper.services.LinkUpdaterService;
import java.net.URI;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import backend.academy.linktracker.scrapper.dto.LinkBatch;
import org.springframework.web.client.HttpClientErrorException;

@Service
@Slf4j
public class LinkUpdaterServiceImpl implements LinkUpdaterService {
    private final LinkRepository linkRepository;
    private final GitHubClient gitHubClient;
    private final StackOverflowClient stackOverflowClient;
    private final BotClientApi botClient;
    private final SubscriptionRepository subscriptionRepository;
    private final RepositoryProperties repositoryProperties;

    private static final Pattern githubPatter = Pattern.compile("github\\.com/(?<owner>[^/]+)/(?<repo>[^/]+)");
    private static final Pattern stackoverflowPattern = Pattern.compile("stackoverflow\\.com/questions/(?<id>[^/]+)");
    private static final String UPDATE_BY_LINK = "Обновление по ссылке: ";
    private static final int START_VALUE_OF_PROCESS_IDENTIFIER = 0;

    public LinkUpdaterServiceImpl(
        LinkRepository linkRepository,
        GitHubClient gitHubClient,
        BotClientApi botClient,
        StackOverflowClient stackOverflowClient,
        SubscriptionRepository subscriptionRepository,
        RepositoryProperties repositoryProperties) {

        this.linkRepository = linkRepository;
        this.gitHubClient = gitHubClient;
        this.botClient = botClient;
        this.stackOverflowClient = stackOverflowClient;
        this.subscriptionRepository = subscriptionRepository;
        this.repositoryProperties = repositoryProperties;
    }

    @Override
    public void update() {
        int lastProcessedLinkIdentifier = START_VALUE_OF_PROCESS_IDENTIFIER;

        while (true) {
            LinkBatch linkBatch =
                    linkRepository.getLinks(lastProcessedLinkIdentifier, repositoryProperties.linksLimit());
            List<LinkDomain> linkDomainsToProcess = linkBatch.linksToPrecess();
            lastProcessedLinkIdentifier = linkBatch.lastProcessIdentifier();

            if(linkDomainsToProcess.isEmpty()) return;

            List<LinkWithUpdateDate> linkDomainsToUpdate = linkDomainsToProcess.stream()
                .map(this::processLinkDomain)
                .flatMap(Optional::stream)
                .toList();

            if(!linkDomainsToUpdate.isEmpty()) {
                linkRepository.changeDateOfUpdate(linkDomainsToUpdate);
            }
        }
    }

    private Optional<LinkWithUpdateDate> processLinkDomain(LinkDomain linkDomain) {
        String link = linkDomain.getLink().toString();

        OffsetDateTime dateOfLastResourceUpdate = fetchUpdate(link);

        if(dateOfLastResourceUpdate == null) return Optional.empty();

        if(linkDomain.getUpdatedDateTime().isBefore(dateOfLastResourceUpdate)) {
            noticeUser(linkDomain.getId(), linkDomain.getLink());

            return Optional.of(new LinkWithUpdateDate(link, dateOfLastResourceUpdate));
        }
        return Optional.empty();
    }

    private void noticeUser(long linkId, URI uri) {
        int lastProcessIdentifier = START_VALUE_OF_PROCESS_IDENTIFIER;

        while(true) {
            SubscribersBatch subscribersBatch = subscriptionRepository.getSubscribersOfLink(
                    lastProcessIdentifier, repositoryProperties.chatsLimit(), linkId);

            List<Long> chatsIdToNotice = subscribersBatch.chatIds();
            lastProcessIdentifier = subscribersBatch.lastProcessIdentifier();

            if(chatsIdToNotice.isEmpty()) return;

            requestToBot(linkId, uri, chatsIdToNotice);

            log.atInfo()
                .addKeyValue("action", "request to bot")
                .addKeyValue("link", uri.toString())
                .log();
        }

    }

    private void requestToBot(long link_id, URI uri, List<Long> chatIds) {
        try {
            LinkUpdate linkUpdate = new LinkUpdate(
                link_id,
                uri,
                UPDATE_BY_LINK + uri.toString(),
                chatIds);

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

    private OffsetDateTime fetchUpdate(String link) {
        Matcher stackOverlowMatcher = stackoverflowPattern.matcher(link);
        Matcher gitHubMather = githubPatter.matcher(link);

        if(stackOverlowMatcher.find()) {
            var date = getUpdateFromStackOverflow(link, stackOverlowMatcher);

            log.atInfo()
                .addKeyValue("action", "requestToStackoverflowLink")
                .addKeyValue("link", link)
                .log();

            return date;
        } else if (gitHubMather.find()) {
            var date = getUpdateFromGitHub(link, gitHubMather);

            log.atInfo()
                .addKeyValue("action", "requestToGitHubLink")
                .addKeyValue("link", link)
                .log();

            return date;
        }

        return null;
    }


    private OffsetDateTime getUpdateFromStackOverflow(String link, Matcher stackOverlowMatcher) {
        try {
            String id = stackOverlowMatcher.group("id");

            return stackOverflowClient.getLastUpdate(id).items().getFirst().dateOfdLastUpdate();
        } catch (Exception e) {
            log.atError()
                .addKeyValue("action", "fail to get response from stackoverflow")
                .addKeyValue("link", link)
                .log();
            e.printStackTrace();

            return null;
        }
    }

    private OffsetDateTime getUpdateFromGitHub(String link, Matcher gitHubMatcher) {
        try {
            String owner = gitHubMatcher.group("owner");
            String repo = gitHubMatcher.group("repo");

            return gitHubClient.getLastUpdate(owner, repo).dateOfLastUpdate();
        } catch (Exception e) {
            log.atError()
                .addKeyValue("action", "fail to get response from github")
                .addKeyValue("link", link)
                .log();
            e.printStackTrace();

            return null;
        }
    }
}
