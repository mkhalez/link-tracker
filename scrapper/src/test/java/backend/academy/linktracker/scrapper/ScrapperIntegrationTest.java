package backend.academy.linktracker.scrapper;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.containing;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.stubFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlMatching;
import static com.github.tomakehurst.wiremock.client.WireMock.verify;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static com.github.tomakehurst.wiremock.stubbing.Scenario.STARTED;

import java.net.URI;
import java.net.URISyntaxException;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import backend.academy.linktracker.scrapper.domain.repositories.ChatRepository;
import backend.academy.linktracker.scrapper.domain.repositories.LinkRepository;
import backend.academy.linktracker.scrapper.domain.repositories.SubscriptionRepository;
import backend.academy.linktracker.scrapper.domain.repositories.TagRepository;
import backend.academy.linktracker.scrapper.services.ChatService;
import backend.academy.linktracker.scrapper.services.LinkService;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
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

    @Test
    void CheckSchedulerSendUpdateSubscribers() throws URISyntaxException {
        OffsetDateTime lastUpdate = OffsetDateTime.of(2006, 4, 12, 9, 7, 0, 0, ZoneOffset.ofHours(0));
        String link = "https://github.com/mkhalez/testbot";
        URI uri = URI.create(link);
        List<String> tags = List.of("tag1", "tag2");

        stubFor(get(urlMatching("/mkhalez/testbot"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("""
                            {
                            "updated_at": "2025-11-07T10:00:00Z"
                            }
                            """)));

        stubFor(post(urlMatching("/updates"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("{}")));

        chatService.registerChat(1);
        linkRepository.addLink(uri, lastUpdate);
        subscriptionRepository.addSubscription(1, uri);
        tagRepository.addTags(tags, uri, 1);

        Awaitility.await()
                .atMost(10, TimeUnit.SECONDS)
                .pollInterval(100, TimeUnit.MILLISECONDS)
                .untilAsserted(() -> {
                    verify(postRequestedFor(urlMatching("/updates"))
                            .withRequestBody(containing("\"tgChatIds\":[1]")));
                });
    }

    @Test
    void CheckIncorrectResponseFromGitHub() throws URISyntaxException {
        OffsetDateTime lastUpdate = OffsetDateTime.of(2006, 4, 12, 9, 7, 0, 0, ZoneOffset.ofHours(0));
        String link = "https://github.com/mkhalez/testbot";
        URI uri = URI.create(link);
        List<String> tags = List.of("tag1", "tag2");

        stubFor(get(urlMatching("/mkhalez/testbot"))
                .inScenario("CheckIncorrectResponseFromGitHub")
                .whenScenarioStateIs(STARTED)
                .willReturn(aResponse()
                        .withStatus(404)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE))
                .willSetStateTo("FilResponse"));

        stubFor(get(urlMatching("/mkhalez/testbot"))
                .inScenario("CheckIncorrectResponseFromGitHub")
                .whenScenarioStateIs("FilResponse")
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("""
                            {
                            "updated_at": "2025-11-07T10:00:00Z"
                            }
                            """)));

        stubFor(post(urlMatching("/updates"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("{}")));

        chatService.registerChat(1);
        linkRepository.addLink(uri, lastUpdate);
        subscriptionRepository.addSubscription(1, uri);
        tagRepository.addTags(tags, uri, 1);

        Awaitility.await()
                .atMost(25, TimeUnit.SECONDS)
                .pollInterval(100, TimeUnit.MILLISECONDS)
                .untilAsserted(() -> {
                    verify(postRequestedFor(urlMatching("/updates"))
                            .withRequestBody(containing("\"tgChatIds\":[1]")));
                });
    }
}
