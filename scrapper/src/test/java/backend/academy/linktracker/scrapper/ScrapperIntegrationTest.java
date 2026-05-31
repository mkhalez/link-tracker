package backend.academy.linktracker.scrapper;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.matching;
import static com.github.tomakehurst.wiremock.client.WireMock.stubFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathMatching;
import static com.github.tomakehurst.wiremock.client.WireMock.verify;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.grpc.bot.BatchLinkUpdate;
import backend.academy.linktracker.grpc.bot.BotServiceGrpc;
import backend.academy.linktracker.grpc.bot.FailLinkUpdate;
import backend.academy.linktracker.scrapper.domain.repositories.ChatRepository;
import backend.academy.linktracker.scrapper.domain.repositories.LinkRepository;
import backend.academy.linktracker.scrapper.domain.repositories.SubscriptionRepository;
import backend.academy.linktracker.scrapper.domain.repositories.TagRepository;
import backend.academy.linktracker.scrapper.services.ChatService;
import com.github.tomakehurst.wiremock.stubbing.Scenario;
import com.google.protobuf.Empty;
import java.net.URI;
import java.net.URISyntaxException;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.wiremock.spring.EnableWireMock;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("test")
@EnableWireMock
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
public class ScrapperIntegrationTest {
    @Autowired
    private PostgreSQLContainer postgreSQLContainer;

    @Autowired
    private ChatService chatService;

    @Autowired
    private ChatRepository chatRepository;

    @Autowired
    private LinkRepository linkRepository;

    @Autowired
    private SubscriptionRepository subscriptionRepository;

    @Autowired
    private TagRepository tagRepository;

    @MockitoBean
    private BotServiceGrpc.BotServiceBlockingStub botServiceBlockingStub;

    @Test
    void CheckSchedulerSendUpdateSubscribers() throws URISyntaxException {
        OffsetDateTime lastUpdate = OffsetDateTime.of(2006, 4, 12, 9, 7, 0, 0, ZoneOffset.ofHours(0));
        String link = "https://github.com/mkhalez/testbot";
        URI uri = URI.create(link);
        List<String> tags = List.of("tag1", "tag2");
        ArgumentCaptor<BatchLinkUpdate> captor = ArgumentCaptor.forClass(BatchLinkUpdate.class);
        String scenarioName = "GitHub Updates";

        chatService.registerChat(1);
        linkRepository.addLink(uri, lastUpdate);
        subscriptionRepository.addSubscription(1, uri);
        tagRepository.addTags(tags, uri, 1);

        stubFor(get(urlPathMatching("/mkhalez/testbot/issues"))
                .inScenario(scenarioName)
                .whenScenarioStateIs(Scenario.STARTED)
                .withQueryParam("per_page", matching(".*"))
                .withQueryParam("sort", matching(".*"))
                .withQueryParam("direction", matching(".*"))
                .withQueryParam("since", matching(".*"))
                .withQueryParam("page", matching(".*"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("""
                            [
                              {
                                "title": "Found a bug in scheduler",
                                "created_at": "2026-04-26T10:00:00Z",
                                "body": "The software developer decided to write a very long description for this specific task to ensure that the character limit was exceeded. It is important to test how the system handles longer senten...",
                                "user": {
                                  "login": "mkh-alez"
                                },
                                "pull_request": null
                              }
                            ]
                            """))
                .willSetStateTo("No More Updates"));

        stubFor(get(urlPathMatching("/mkhalez/testbot/issues"))
                .inScenario(scenarioName)
                .whenScenarioStateIs("No More Updates")
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("[]")));

        when(botServiceBlockingStub.withDeadlineAfter(
                        org.mockito.ArgumentMatchers.anyLong(), org.mockito.ArgumentMatchers.any()))
                .thenReturn(botServiceBlockingStub);
        when(botServiceBlockingStub.updateBot(captor.capture())).thenReturn(Empty.getDefaultInstance());

        Awaitility.await()
                .atMost(10, TimeUnit.SECONDS)
                .pollInterval(100, TimeUnit.MILLISECONDS)
                .untilAsserted(() -> {
                    verify(botServiceBlockingStub, atLeastOnce()).updateBot(captor.capture());
                });
        BatchLinkUpdate linkUpdate = captor.getValue();

        assertThat(linkUpdate.getUpdates(0).getDescriptionPreview())
                .isEqualTo("The software developer decided to write a very long description for this specific task to"
                        + " ensure that the character limit was exceeded. It is important to test how the system"
                        + " handles longer senten...");
        assertThat(linkUpdate.getUrl()).isEqualTo("https://github.com/mkhalez/testbot");
        assertThat(linkUpdate.getUpdates(0).getTypeOfEvent()).isEqualTo("issue");
        assertThat(linkUpdate.getTgChatIdsList().size()).isEqualTo(1);
        assertThat(linkUpdate.getTgChatIdsList().get(0)).isEqualTo(1);
    }

    @Test
    void CheckSchedulerSendUpdateSubscribersForStackOverflow() throws URISyntaxException {
        OffsetDateTime lastUpdate = OffsetDateTime.of(2006, 4, 12, 9, 7, 0, 0, ZoneOffset.ofHours(0));
        String link = "https://stackoverflow.com/questions/12345678/how-to-fix-bug";
        URI uri = URI.create(link);
        List<String> tags = List.of("tag1", "tag2");
        ArgumentCaptor<BatchLinkUpdate> captor = ArgumentCaptor.forClass(BatchLinkUpdate.class);
        String scenarioName = "StackOverflow Updates";

        chatService.registerChat(1);
        linkRepository.addLink(uri, lastUpdate);
        subscriptionRepository.addSubscription(1, uri);
        tagRepository.addTags(tags, uri, 1);

        stubFor(get(urlPathMatching("/12345678"))
                .inScenario(scenarioName)
                .whenScenarioStateIs(Scenario.STARTED)
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("""
                            {
                                "items": [
                                    {
                                        "title": "Conflict between &quot;Approachable concurrency&quot; vs &quot;nonisolated(nonsending) by Default&quot; vs &quot;Default actor isolation&quot; settings in Xcode"
                                    }
                                ]
                            }
                            """))
                .willSetStateTo("Get Answers"));

        stubFor(get(urlPathMatching("/12345678/answers"))
                .inScenario(scenarioName)
                .whenScenarioStateIs("Get Answers")
                .withQueryParam("site", matching(".*"))
                .withQueryParam("key", matching(".*"))
                .withQueryParam("pagesize", matching(".*"))
                .withQueryParam("order", matching(".*"))
                .withQueryParam("sort", matching(".*"))
                .withQueryParam("filter", matching(".*"))
                .withQueryParam("page", matching(".*"))
                .withQueryParam("fromdate", matching(".*"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("""
                            {
                              "items": [
                                {
                                  "title": "How to fix bug",
                                  "owner": {
                                    "display_name": "mkh-alez"
                                  },
                                  "creation_date": 1745664000,
                                  "body": "The software developer decided to write a very long answer for this specific question to ensure that the character limit was exceeded. It is important to test how the system handles longer senten..."
                                }
                              ]
                            }
                            """))
                .willSetStateTo("No More Answers"));

        stubFor(get(urlPathMatching("/12345678/answers"))
                .inScenario(scenarioName)
                .whenScenarioStateIs("No More Answers")
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("""
                            {
                              "items": []
                            }
                            """)));

        stubFor(get(urlPathMatching("/12345678/comments"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("""
                            {
                              "items": []
                            }
                            """)));

        when(botServiceBlockingStub.withDeadlineAfter(
                        org.mockito.ArgumentMatchers.anyLong(), org.mockito.ArgumentMatchers.any()))
                .thenReturn(botServiceBlockingStub);
        when(botServiceBlockingStub.updateBot(captor.capture())).thenReturn(Empty.getDefaultInstance());

        Awaitility.await()
                .atMost(10, TimeUnit.SECONDS)
                .pollInterval(100, TimeUnit.MILLISECONDS)
                .untilAsserted(() -> {
                    verify(botServiceBlockingStub, atLeastOnce()).updateBot(captor.capture());
                });

        BatchLinkUpdate linkUpdate = captor.getValue();

        assertThat(linkUpdate.getUpdates(0).getDescriptionPreview())
                .isEqualTo("The software developer decided to write a very long answer for this specific question to"
                        + " ensure that the character limit was exceeded. It is important to test how the system"
                        + " handles longer senten...");
        assertThat(linkUpdate.getUrl()).isEqualTo("https://stackoverflow.com/questions/12345678/how-to-fix-bug");
        assertThat(linkUpdate.getUpdates(0).getTypeOfEvent()).isEqualTo("вопрос");
        assertThat(linkUpdate.getTgChatIdsList().size()).isEqualTo(1);
        assertThat(linkUpdate.getTgChatIdsList().get(0)).isEqualTo(1);
    }

    @Test
    void CheckSchedulerSendFailNoticeWhenGitHubUnavailable() throws URISyntaxException {
        OffsetDateTime lastUpdate = OffsetDateTime.of(2006, 4, 12, 9, 7, 0, 0, ZoneOffset.ofHours(0));
        String link = "https://github.com/mkhalez/testbot";
        URI uri = URI.create(link);
        List<String> tags = List.of("tag1", "tag2");
        ArgumentCaptor<FailLinkUpdate> captor = ArgumentCaptor.forClass(FailLinkUpdate.class);

        chatService.registerChat(1);
        linkRepository.addLink(uri, lastUpdate);
        subscriptionRepository.addSubscription(1, uri);
        tagRepository.addTags(tags, uri, 1);

        stubFor(get(urlPathMatching("/mkhalez/testbot/issues"))
                .willReturn(aResponse()
                        .withStatus(503)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("""
                            {
                              "message": "Service Unavailable"
                            }
                            """)));

        when(botServiceBlockingStub.withDeadlineAfter(
                        org.mockito.ArgumentMatchers.anyLong(), org.mockito.ArgumentMatchers.any()))
                .thenReturn(botServiceBlockingStub);
        when(botServiceBlockingStub.failUpdateLink(captor.capture())).thenReturn(Empty.getDefaultInstance());

        Awaitility.await()
                .atMost(10, TimeUnit.SECONDS)
                .pollInterval(100, TimeUnit.MILLISECONDS)
                .untilAsserted(() -> {
                    verify(botServiceBlockingStub, atLeastOnce()).failUpdateLink(captor.capture());
                });

        var failUpdate = captor.getValue();

        assertThat(failUpdate.getUrl()).isEqualTo("https://github.com/mkhalez/testbot");
        assertThat(failUpdate.getTgChatIdsList().size()).isEqualTo(1);
        assertThat(failUpdate.getTgChatIdsList().get(0)).isEqualTo(1);
    }
}
