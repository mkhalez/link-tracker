package backend.academy.linktracker.scrapper.services.implementation;

import backend.academy.linktracker.grpc.bot.BotServiceGrpc;
import backend.academy.linktracker.grpc.bot.LinkUpdate;
import backend.academy.linktracker.scrapper.clients.GitHubClient;
import backend.academy.linktracker.scrapper.clients.StackOverflowClient;
import backend.academy.linktracker.scrapper.clients.dto.LastUpdate;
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
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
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

    private static final Pattern githubPatter = Pattern.compile("github\\.com/(?<owner>[^/]+)/(?<repo>[^/]+)");
    private static final Pattern stackoverflowPattern = Pattern.compile("stackoverflow\\.com/questions/(?<id>[^/]+)");
    private static final int START_VALUE_OF_PROCESS_IDENTIFIER = 0;
    private static final int START_PAGE = 1;
    private static final String ANSWER_TYPE = "answer";
    private static final String COMMENT_TYPE = "comment";
    private static final String EMPTY_DESCRIPTION = "отсутсвует";
    private String currentTitleOfStackOverflowQuestion = "undefined";
    private static final int INDEX_OF_FIRST_ELEMENT = 0;

    public LinkUpdaterServiceImpl(
            LinkRepository linkRepository,
            GitHubClient gitHubClient,
            BotServiceGrpc.BotServiceBlockingStub botServiceBlockingStub,
            StackOverflowClient stackOverflowClient,
            SubscriptionRepository subscriptionRepository,
            RepositoryProperties repositoryProperties) {

        this.linkRepository = linkRepository;
        this.gitHubClient = gitHubClient;
        this.botServiceBlockingStub = botServiceBlockingStub;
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
            List<? extends LastUpdate> dateOfLastResourceUpdateList = fetchUpdate(link, dateOfLastCreateFromDb, currentPage);

            if (dateOfLastResourceUpdateList.isEmpty()) return new LinkWithUpdateDate(link,  Optional.ofNullable(newLastCreatedTime));

            List<? extends LastUpdate> toNoticeUserList = dateOfLastResourceUpdateList.stream()
                .filter(item -> dateOfLastCreateFromDb.isBefore(item.getCreationDate()))
                .toList();

            for(var toNoticeUser : toNoticeUserList) {
                noticeUser(linkDomain.getId(), linkDomain.getLink(), toNoticeUser);
                newLastCreatedTime = toNoticeUser.getCreationDate();
            }

            currentPage++;
        }
    }

    private void noticeUser(long linkId, URI uri, LastUpdate lastUpdateGitHubActivity) {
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
                              LastUpdate lastUpdateActivity) {
        String link = uri.toString();
        String descriptionPreview = lastUpdateActivity.getPreviewText() == null ? EMPTY_DESCRIPTION : lastUpdateActivity.getPreviewText();
            LinkUpdate linkUpdate = LinkUpdate.newBuilder()
                .setId(link_id)
                .setUrl(link)
                .addAllTgChatIds(chatIds)
                .setTitle(lastUpdateActivity.getTitle())
                .setUserName(lastUpdateActivity.getUserName())
                .setTimeOfCreating(lastUpdateActivity.getCreationDate().toString())
                .setDescriptionPreview(descriptionPreview)
                .setTypeOfIssue(lastUpdateActivity.getType())
                .build();

        botServiceBlockingStub.updateBot(linkUpdate);
    }

    private List<? extends LastUpdate> fetchUpdate(String link, OffsetDateTime dateOfLastCreateFromDb, int page) {
        Matcher stackOverlowMatcher = stackoverflowPattern.matcher(link);
        Matcher gitHubMather = githubPatter.matcher(link);

        if (stackOverlowMatcher.find()) {
            List<? extends LastUpdate> data = getUpdateFromStackOverflow(link, stackOverlowMatcher, dateOfLastCreateFromDb, page);

            log.atInfo()
                    .addKeyValue("action", "requestToStackoverflowLink")
                    .addKeyValue("link", link)
                    .log();

            return data;
        } else if (gitHubMather.find()) {
            List<? extends LastUpdate> data = getUpdateFromGitHub(link, gitHubMather, dateOfLastCreateFromDb, page);

            log.atInfo()
                    .addKeyValue("action", "requestToGitHubLink")
                    .addKeyValue("link", link)
                    .log();

            return data;
        }
        return null;
    }

    private List<? extends LastUpdate> getUpdateFromStackOverflow(String link,
                                                        Matcher stackOverlowMatcher,
                                                        OffsetDateTime dateOfLastCreateFromDb,
                                                        int page) {
        try {
            String id = stackOverlowMatcher.group("id");

            var answerData =  stackOverflowClient.getLastAnswerUpdate(id, page, dateOfLastCreateFromDb.toEpochSecond()).items();
            var commentData =  stackOverflowClient.getLastCommentUpdate(id, page, dateOfLastCreateFromDb.toEpochSecond()).items();

            if(!answerData.isEmpty()) currentTitleOfStackOverflowQuestion = answerData.get(INDEX_OF_FIRST_ELEMENT).getTitle();
            answerData.forEach(data -> data.setType(ANSWER_TYPE));
            commentData.forEach(data -> {
                data.setType(COMMENT_TYPE);
                data.setTitle(currentTitleOfStackOverflowQuestion);
            });

            answerData.addAll(commentData);

            answerData.sort(Comparator.comparing(LastUpdate::getCreationDate));

            return answerData;
        } catch (Exception e) {
            log.atError()
                    .addKeyValue("action", "fail to get response from stackoverflow")
                    .addKeyValue("link", link)
                    .log();
            e.printStackTrace();

            return null;
        }
    }

    private List<? extends LastUpdate> getUpdateFromGitHub(String link,
                                                               Matcher gitHubMatcher,
                                                               OffsetDateTime dateOfLastCreateFromDb,
                                                               int page) {
        try {
            String owner = gitHubMatcher.group("owner");
            String repo = gitHubMatcher.group("repo");

            return gitHubClient.getLastUpdate(owner,repo,dateOfLastCreateFromDb, page);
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
