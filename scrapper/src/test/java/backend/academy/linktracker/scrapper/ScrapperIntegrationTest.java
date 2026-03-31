package backend.academy.linktracker.scrapper;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.containing;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.stubFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlMatching;
import static com.github.tomakehurst.wiremock.client.WireMock.verify;
import static com.github.tomakehurst.wiremock.stubbing.Scenario.STARTED;

import backend.academy.linktracker.scrapper.domain.repositories.InMemoryRepository;
import java.net.URI;
import java.net.URISyntaxException;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.concurrent.TimeUnit;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.wiremock.spring.EnableWireMock;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("test")
@EnableWireMock
public class ScrapperIntegrationTest {
    @Autowired
    InMemoryRepository repository;

    @Test
    void CheckSchedulerSendUpdateSubscribers() throws URISyntaxException {
        OffsetDateTime lastUpdate = OffsetDateTime.of(1961, 4, 12, 9, 7, 0, 0, ZoneOffset.ofHours(0));
        String link = "https://github.com/mkhalez/testbot";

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

        repository.registerChat(1);
        repository.registerChat(2);
        repository.registerChat(3);
        repository.addLink(1, new URI(link), new ArrayList<>(), lastUpdate);
        repository.addLink(2, new URI(link), new ArrayList<>(), lastUpdate);

        Awaitility.await()
                .atMost(5, TimeUnit.SECONDS)
                .pollInterval(100, TimeUnit.MILLISECONDS)
                .untilAsserted(() -> {
                    verify(postRequestedFor(urlMatching("/updates"))
                            .withRequestBody(containing("\"tgChatIds\":[1,2]")));
                });
    }

    @Test
    void CheckIncorrectResponseFromGitHub() throws URISyntaxException {
        OffsetDateTime lastUpdate = OffsetDateTime.of(1961, 4, 12, 9, 7, 0, 0, ZoneOffset.ofHours(0));
        String link = "https://github.com/mkhalez/testbot";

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

        repository.registerChat(1);
        repository.registerChat(2);
        repository.registerChat(3);
        repository.addLink(1, new URI(link), new ArrayList<>(), lastUpdate);
        repository.addLink(2, new URI(link), new ArrayList<>(), lastUpdate);

        Awaitility.await()
                .atMost(5, TimeUnit.SECONDS)
                .pollInterval(100, TimeUnit.MILLISECONDS)
                .untilAsserted(() -> {
                    verify(postRequestedFor(urlMatching("/updates"))
                            .withRequestBody(containing("\"tgChatIds\":[1,2]")));
                });
    }
}
