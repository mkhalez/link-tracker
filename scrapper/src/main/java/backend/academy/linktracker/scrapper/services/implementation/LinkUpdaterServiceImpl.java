package backend.academy.linktracker.scrapper.services.implementation;

import backend.academy.linktracker.scrapper.clients.GitHubClient;
import backend.academy.linktracker.scrapper.clients.StackOverflowClient;
import backend.academy.linktracker.scrapper.clients.dto.LastUpdate;
import backend.academy.linktracker.scrapper.domain.models.LinkDomain;
import backend.academy.linktracker.scrapper.domain.repositories.LinkRepository;
import backend.academy.linktracker.scrapper.dto.LinkBatch;
import backend.academy.linktracker.scrapper.dto.LinkWithUpdateDate;
import backend.academy.linktracker.scrapper.properties.PoolingProperties;
import backend.academy.linktracker.scrapper.properties.RepositoryProperties;
import backend.academy.linktracker.scrapper.properties.ThreadPullProperties;
import backend.academy.linktracker.scrapper.services.LinkUpdaterService;
import backend.academy.linktracker.scrapper.services.NoticeSender;
import java.time.OffsetDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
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
    private final RepositoryProperties repositoryProperties;
    private final NoticeSender noticeSender;
    private final Executor linkUpdateExecutor;
    private final ThreadPullProperties threadPullProperties;
    private final PoolingProperties poolingProperties;


    private static final Pattern githubPattern = Pattern.compile("github\\.com/(?<owner>[^/]+)/(?<repo>[^/]+)");
    private static final Pattern stackoverflowPattern = Pattern.compile("stackoverflow\\.com/questions/(?<id>[^/]+)");
    private static final int START_VALUE_OF_PROCESS_IDENTIFIER = 0;
    private static final int START_PAGE = 1;
    private static final String ANSWER_TYPE = "вопрос";
    private static final String COMMENT_TYPE = "комментарий";
    private static final boolean SUCCESS_LINK_PROCESS = true;
    private static final boolean FAIL_LINK_PROCESS = false;
    private static final String EMPTY_DESCRIPTION = "отсутсвует";

    public LinkUpdaterServiceImpl(
            LinkRepository linkRepository,
            GitHubClient gitHubClient,
            StackOverflowClient stackOverflowClient,
            RepositoryProperties repositoryProperties,
            NoticeSender noticeSender,
            Executor linkUpdateExecutor,
            ThreadPullProperties threadPullProperties,
            PoolingProperties poolingProperties) {

        this.linkRepository = linkRepository;
        this.gitHubClient = gitHubClient;
        this.stackOverflowClient = stackOverflowClient;
        this.repositoryProperties = repositoryProperties;
        this.noticeSender = noticeSender;
        this.linkUpdateExecutor = linkUpdateExecutor;
        this.threadPullProperties = threadPullProperties;
        this.poolingProperties = poolingProperties;
    }

    @Override
    public void update() {
        int lastProcessedLinkIdentifier = START_VALUE_OF_PROCESS_IDENTIFIER;

        int count = 0;
        while (count < poolingProperties.getMaxPageNumberLinks()) {
            LinkBatch linkBatch =
                    linkRepository.getLinks(lastProcessedLinkIdentifier, repositoryProperties.linksLimit());
            List<LinkDomain> linkDomainsToProcess = linkBatch.linksToPrecess();
            lastProcessedLinkIdentifier = linkBatch.lastProcessIdentifier();

            if (linkDomainsToProcess.isEmpty()) return;

            List<CompletableFuture<LinkWithUpdateDate>> result = linkDomainsToProcess.stream()
                    .map(linkDomain -> CompletableFuture.supplyAsync(
                                    () -> processLinkDomain(linkDomain), linkUpdateExecutor)
                            .exceptionally(ex -> {
                                String link = linkDomain.getLink().toString();
                                log.atError()
                                        .addKeyValue("action", "fail to get response from external service")
                                        .addKeyValue("link", link)
                                        .setCause(ex)
                                        .log();

                                noticeSender.sendNoticeAboutOperation(
                                        linkDomain.getId(), linkDomain.getLink(), null, FAIL_LINK_PROCESS);

                                return new LinkWithUpdateDate(link, Optional.empty());
                            }))
                    .toList();

            CompletableFuture.allOf(result.toArray(new CompletableFuture<?>[0])).join();

            List<LinkWithUpdateDate> linkDomainsToUpdate = result.stream()
                    .map(CompletableFuture::join)
                    .filter(linkWithUpdateDate ->
                            linkWithUpdateDate.dateOfLastUpdate().isPresent())
                    .toList();

            if (!linkDomainsToUpdate.isEmpty()) {
                linkRepository.changeDateOfUpdate(linkDomainsToUpdate);
            }

            count++;
        }
    }

    private LinkWithUpdateDate processLinkDomain(LinkDomain linkDomain) {
        String link = linkDomain.getLink().toString();
        OffsetDateTime dateOfLastCreateFromDb = linkDomain.getUpdatedDateTime();

        int currentPage = START_PAGE;
        OffsetDateTime newLastCreatedTime = null;

        String currentTitle = null;
        var stackOverflowMatcher = stackoverflowPattern.matcher(link);
        if (stackOverflowMatcher.find()) {
            String id = stackOverflowMatcher.group("id");
            currentTitle = stackOverflowClient
                    .getTitleOfQuestion(id)
                    .items()
                    .getFirst()
                    .title();
        }

        int count = 0;
        while (count < poolingProperties.getMaxPageNumberExternalService()) {
            List<? extends LastUpdate> dateOfLastResourceUpdateList =
                    fetchUpdate(link, dateOfLastCreateFromDb, currentPage);

            if (dateOfLastResourceUpdateList.isEmpty())
                return new LinkWithUpdateDate(link, Optional.ofNullable(newLastCreatedTime));

            if (currentTitle != null) {
                String finalCurrentTitle = currentTitle;
                dateOfLastResourceUpdateList.stream()
                        .filter(u -> u.getTitle() == null)
                        .forEach(u -> u.setTitle(finalCurrentTitle));
            }

            var toNoticeUserList = dateOfLastResourceUpdateList.stream()
                    .filter(item -> dateOfLastCreateFromDb.isBefore(item.getCreationDate()))
                    .map(lastUpdateActivity -> {
                        String previewText = lastUpdateActivity.getPreviewText() == null ? EMPTY_DESCRIPTION : lastUpdateActivity.getPreviewText();
                        lastUpdateActivity.setBody(previewText);
                        return lastUpdateActivity;
                    })
                    .toList();

            if(!toNoticeUserList.isEmpty()) {
//                newLastCreatedTime = toNoticeUser.getCreationDate();
                noticeSender.sendNoticeAboutOperation(
                    linkDomain.getId(),
                    linkDomain.getLink(),
                    toNoticeUserList,
                    SUCCESS_LINK_PROCESS);
            }

            currentPage++;
            count++;
        }
    }

    private List<? extends LastUpdate> fetchUpdate(String link, OffsetDateTime dateOfLastCreateFromDb, int page) {
        Matcher stackOverlowMatcher = stackoverflowPattern.matcher(link);
        Matcher gitHubMather = githubPattern.matcher(link);

        if (stackOverlowMatcher.find()) {
            List<? extends LastUpdate> data =
                    getUpdateFromStackOverflow(stackOverlowMatcher, dateOfLastCreateFromDb, page);

            log.atInfo()
                    .addKeyValue("action", "requestToStackoverflowLink")
                    .addKeyValue("link", link)
                    .log();

            return data;
        } else if (gitHubMather.find()) {
            List<? extends LastUpdate> data = getUpdateFromGitHub(gitHubMather, dateOfLastCreateFromDb, page);

            log.atInfo()
                    .addKeyValue("action", "requestToGitHubLink")
                    .addKeyValue("link", link)
                    .log();

            return data;
        }
        return null;
    }

    private List<? extends LastUpdate> getUpdateFromStackOverflow(
            Matcher stackOverlowMatcher, OffsetDateTime dateOfLastCreateFromDb, int page) {

        String id = stackOverlowMatcher.group("id");

        var answerData = stackOverflowClient
                .getLastAnswerUpdate(id, page, dateOfLastCreateFromDb.toEpochSecond())
                .items();
        var commentData = stackOverflowClient
                .getLastCommentUpdate(id, page, dateOfLastCreateFromDb.toEpochSecond())
                .items();

        answerData.forEach(data -> data.setType(ANSWER_TYPE));
        commentData.forEach(data -> data.setType(COMMENT_TYPE));

        answerData.addAll(commentData);

        answerData.sort(Comparator.comparing(LastUpdate::getCreationDate));

        return answerData;
    }

    private List<? extends LastUpdate> getUpdateFromGitHub(
            Matcher gitHubMatcher, OffsetDateTime dateOfLastCreateFromDb, int page) {
        String owner = gitHubMatcher.group("owner");
        String repo = gitHubMatcher.group("repo");

        return gitHubClient.getLastUpdate(owner, repo, dateOfLastCreateFromDb, page);
    }
}
