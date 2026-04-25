package backend.academy.linktracker.scrapper.services.implementation;

import backend.academy.linktracker.grpc.bot.BotServiceGrpc;
import backend.academy.linktracker.grpc.bot.LinkUpdate;
import backend.academy.linktracker.scrapper.clients.GitHubClient;
import backend.academy.linktracker.scrapper.clients.StackOverflowClient;
import backend.academy.linktracker.scrapper.clients.dto.LastUpdateGitHubActivity;
import backend.academy.linktracker.scrapper.domain.models.LinkDomain;
import backend.academy.linktracker.scrapper.domain.repositories.LinkRepository;
import backend.academy.linktracker.scrapper.domain.repositories.SubscriptionRepository;
import backend.academy.linktracker.scrapper.dto.LinkBatch;
import backend.academy.linktracker.scrapper.dto.LinkWithUpdateDate;
import backend.academy.linktracker.scrapper.dto.SubscribersBatch;
import backend.academy.linktracker.scrapper.properties.GithubProperties;
import backend.academy.linktracker.scrapper.properties.RepositoryProperties;
import backend.academy.linktracker.scrapper.services.LinkUpdaterService;
import java.net.URI;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import com.google.protobuf.Timestamp;
import lombok.extern.slf4j.Slf4j;
import org.springframework.grpc.server.service.GrpcService;

@Slf4j
@GrpcService
public class LinkUpdaterServiceImpl implements LinkUpdaterService {
    private final LinkRepository linkRepository;
    private final GitHubClient gitHubClient;
    private final StackOverflowClient stackOverflowClient;
    private final BotServiceGrpc.BotServiceBlockingStub botServiceBlockingStub;
    private final SubscriptionRepository subscriptionRepository;
    private final RepositoryProperties repositoryProperties;
    private final GithubProperties githubProperties;

    private static final Pattern githubPatter = Pattern.compile("github\\.com/(?<owner>[^/]+)/(?<repo>[^/]+)");
    private static final Pattern stackoverflowPattern = Pattern.compile("stackoverflow\\.com/questions/(?<id>[^/]+)");
    private static final int START_VALUE_OF_PROCESS_IDENTIFIER = 0;
    private static final int START_PAGE = 1;
    private static final String PULL_REQUEST_TYPE = "pull request";
    private static final String ISSUE_TYPE = "issue";
    private static final String EMPTY_DESCRIPTION = "отсутсвует";

    public LinkUpdaterServiceImpl(
            LinkRepository linkRepository,
            GitHubClient gitHubClient,
            BotServiceGrpc.BotServiceBlockingStub botServiceBlockingStub,
            StackOverflowClient stackOverflowClient,
            SubscriptionRepository subscriptionRepository,
            RepositoryProperties repositoryProperties,
            GithubProperties githubProperties) {

        this.linkRepository = linkRepository;
        this.gitHubClient = gitHubClient;
        this.botServiceBlockingStub = botServiceBlockingStub;
        this.stackOverflowClient = stackOverflowClient;
        this.subscriptionRepository = subscriptionRepository;
        this.repositoryProperties = repositoryProperties;
        this.githubProperties = githubProperties;
    }

    @Override
    public void update() {
         int lastProcessedLinkIdentifier = START_VALUE_OF_PROCESS_IDENTIFIER;

        while (true) {
            LinkBatch linkBatch =
                    linkRepository.getLinks(lastProcessedLinkIdentifier, repositoryProperties.linksLimit());
            List<LinkDomain> linkDomainsToProcess = linkBatch.linksToPrecess();
            lastProcessedLinkIdentifier = linkBatch.lastProcessIdentifier();

            if (linkDomainsToProcess.isEmpty()) return;

            List<LinkWithUpdateDate> linkDomainsToUpdate = linkDomainsToProcess.stream()
                    .map(this::processLinkDomain)
                    .filter(linkWithUpdateDate -> linkWithUpdateDate.dateOfLastUpdate().isPresent())
                    .toList();

            if (!linkDomainsToUpdate.isEmpty()) {
                linkRepository.changeDateOfUpdate(linkDomainsToUpdate);
            }
        }
    }

    private LinkWithUpdateDate processLinkDomain(LinkDomain linkDomain) {
        String link = linkDomain.getLink().toString();
        OffsetDateTime dateOfLastCreateFromDb = linkDomain.getUpdatedDateTime();

        int currentPage = START_PAGE;
        OffsetDateTime newLastCreatedTime = null;
        while(true) {
            List<LastUpdateGitHubActivity> dateOfLastResourceUpdateList = fetchUpdate(link, dateOfLastCreateFromDb, currentPage);

            if (dateOfLastResourceUpdateList.isEmpty()) return new LinkWithUpdateDate(link,  Optional.ofNullable(newLastCreatedTime));

            List<LastUpdateGitHubActivity> toNoticeUserList = dateOfLastResourceUpdateList.stream()
                .filter(item -> dateOfLastCreateFromDb.isBefore(item.getDateOfCreate()))
                .toList();

            for(var toNoticeUser : toNoticeUserList) {
                noticeUser(linkDomain.getId(), linkDomain.getLink(), toNoticeUser);
                newLastCreatedTime = toNoticeUser.getDateOfCreate();
            }

            currentPage++;
        }
    }

    private void noticeUser(long linkId, URI uri, LastUpdateGitHubActivity lastUpdateGitHubActivity) {
        int lastProcessIdentifier = START_VALUE_OF_PROCESS_IDENTIFIER;

        while (true) {
            SubscribersBatch subscribersBatch = subscriptionRepository.getSubscribersOfLink(
                    lastProcessIdentifier, repositoryProperties.chatsLimit(), linkId);

            List<Long> chatsIdToNotice = subscribersBatch.chatIds();
            lastProcessIdentifier = subscribersBatch.lastProcessIdentifier();

            if (chatsIdToNotice.isEmpty()) return;

            requestToBot(linkId, uri, chatsIdToNotice, lastUpdateGitHubActivity);

            log.atInfo()
                    .addKeyValue("action", "request to bot")
                    .addKeyValue("link", uri.toString())
                    .log();
        }
    }

    private void requestToBot(long link_id,
                              URI uri,
                              List<Long> chatIds,
                              LastUpdateGitHubActivity lastUpdateGitHubActivity) {
        String link = uri.toString();
        String descriptionPreview = lastUpdateGitHubActivity.getBody() == null ? EMPTY_DESCRIPTION : lastUpdateGitHubActivity.getBody();
            LinkUpdate linkUpdate = LinkUpdate.newBuilder()
                .setId(link_id)
                .setUrl(link)
                .addAllTgChatIds(chatIds)
                .setTitle(lastUpdateGitHubActivity.getTitle())
                .setUserName(lastUpdateGitHubActivity.getUser().getLogin())
                .setTimeOfCreating(lastUpdateGitHubActivity.getDateOfCreate().toString())
                .setDescriptionPreview(descriptionPreview)
                .setTypeOfIssue(getTypeOfIssue(lastUpdateGitHubActivity))
                .build();

        botServiceBlockingStub.updateBot(linkUpdate);
    }

    private String getTypeOfIssue(LastUpdateGitHubActivity lastUpdateGitHubActivity) {
        return lastUpdateGitHubActivity.isPullRequest() ? PULL_REQUEST_TYPE : ISSUE_TYPE;
    }

    private List<LastUpdateGitHubActivity> fetchUpdate(String link, OffsetDateTime dateOfLastCreateFromDb, int page) {
        Matcher stackOverlowMatcher = stackoverflowPattern.matcher(link);
        Matcher gitHubMather = githubPatter.matcher(link);

//        if (stackOverlowMatcher.find()) {
//            var date = getUpdateFromStackOverflow(link, stackOverlowMatcher);
//
//            log.atInfo()
//                    .addKeyValue("action", "requestToStackoverflowLink")
//                    .addKeyValue("link", link)
//                    .log();
//
//            return date;
//        } else
        if (gitHubMather.find()) {
            List<LastUpdateGitHubActivity> date = getUpdateFromGitHub(link, gitHubMather, dateOfLastCreateFromDb, page);

            log.atInfo()
                    .addKeyValue("action", "requestToGitHubLink")
                    .addKeyValue("link", link)
                    .log();

            return date;
        }
//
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

    private List<LastUpdateGitHubActivity> getUpdateFromGitHub(String link, Matcher gitHubMatcher, OffsetDateTime dataOfLastCreateFromDb, int page) {
        try {
            String owner = gitHubMatcher.group("owner");
            String repo = gitHubMatcher.group("repo");

            return gitHubClient.getLastUpdate(owner,
                repo,
                dataOfLastCreateFromDb,
                githubProperties.getPerPage(),
                page,
                githubProperties.getSort(),
                githubProperties.getDirection());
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
