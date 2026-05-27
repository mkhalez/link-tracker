package backend.academy.linktracker.bot;

import backend.academy.linktracker.bot.domain.repositories.ContextRepository;
import backend.academy.linktracker.bot.repository.valkey.ValKeyContextRepository;
import backend.academy.linktracker.bot.service.handlers.implementation.sender.GetLinksService;
import backend.academy.linktracker.bot.service.handlers.implementation.sender.RegisterLinkService;
import backend.academy.linktracker.grpc.scrapper.AddLinkRequest;
import backend.academy.linktracker.grpc.scrapper.ChatIdRequest;
import backend.academy.linktracker.grpc.scrapper.LinkResponse;
import backend.academy.linktracker.grpc.scrapper.LinkServiceGrpc;
import backend.academy.linktracker.grpc.scrapper.ListLinksResponse;
import io.github.ss_bhatt.testcontainers.valkey.ValkeyContainer;
import io.valkey.springframework.data.valkey.core.StringValkeyTemplate;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.PropertySource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.wiremock.spring.EnableWireMock;
import org.assertj.core.api.WithAssertions;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.assertj.core.api.*;
import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.containing;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.stubFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlMatching;
import static org.mockito.Mockito.verify;
import static com.github.tomakehurst.wiremock.stubbing.Scenario.STARTED;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;


@ActiveProfiles("test")
@EnableWireMock
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@PropertySource("classpath:application-test.yaml")
@Import({TestConfig.class, TestcontainersConfiguration.class})
public class ValKeyIntegrationTest {

    @MockitoBean
    private LinkServiceGrpc.LinkServiceBlockingStub linkServiceBlockingStub;

    @Autowired
    static ValkeyContainer valkeyContainer;

    @DynamicPropertySource
    static void overrideProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.valkey.host", () -> valkeyContainer.getHost());
        registry.add("spring.valkey.port", () -> valkeyContainer.getMappedPort(6379));
    }

    @Autowired
    private StringValkeyTemplate stringValkeyTemplate;

    @Autowired
    private GetLinksService getLinksService;

    @Autowired
    private RegisterLinkService registerLinkService;

    @Test
    void checkCachedResultOfListCommand() throws InterruptedException {
        LinkResponse linkResponse1 = LinkResponse.newBuilder()
            .setId(1)
            .setUrl("https://github.com/spring-projects/spring-boot")
            .addAllTags(List.of("java", "spring", "framework"))
            .build();
        LinkResponse linkResponse2 = LinkResponse.newBuilder()
            .setId(2)
            .setUrl("https://github.com/spring-projects/spring-boot2")
            .addAllTags(List.of("help", "programming"))
            .build();
        ListLinksResponse listLinksResponse = ListLinksResponse.newBuilder()
            .addAllLinks(List.of(linkResponse1, linkResponse2))
            .setSize(2)
            .build();
        ChatIdRequest chatIdRequest = ChatIdRequest.newBuilder().setChatId(1).build();

        stubFor(post(urlMatching("/bot[^/]+/getUpdates"))
            .willReturn(aResponse()
                .withStatus(200)
                .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .withBody("""
                            {
                              "ok": true,
                              "result": []
                            }
                            """)));

        stubFor(post(urlMatching("/bot[^/]+/sendMessage"))
            .willReturn(aResponse()
                .withStatus(200)
                .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .withBody("""
                            {
                                "ok" : true
                            }
                            """)));

        when(linkServiceBlockingStub.getLinks(chatIdRequest)).thenReturn(listLinksResponse);

        getLinksService.getLinks(1, null);

        String expectedCashedText = """
            https://github.com/spring-projects/spring-boot
            https://github.com/spring-projects/spring-boot2""";

        assertThat(stringValkeyTemplate.opsForValue().get("list_of_links::1")).contains(expectedCashedText);
    }

    @Test
    void checkUnCachedResultAfterTrackCommand() {
        LinkResponse linkResponse1 = LinkResponse.newBuilder()
            .setId(1)
            .setUrl("https://github.com/spring-projects/spring-boot")
            .addAllTags(List.of("java", "spring", "framework"))
            .build();
        LinkResponse linkResponse2 = LinkResponse.newBuilder()
            .setId(2)
            .setUrl("https://github.com/spring-projects/spring-boot2")
            .addAllTags(List.of("help", "programming"))
            .build();
        ListLinksResponse listLinksResponse = ListLinksResponse.newBuilder()
            .addAllLinks(List.of(linkResponse1, linkResponse2))
            .setSize(2)
            .build();
        ChatIdRequest chatIdRequest = ChatIdRequest.newBuilder().setChatId(1).build();

        AddLinkRequest addLinkRequest = AddLinkRequest.newBuilder()
                .setLink("https://github.com/spring-projects/spring-boot3")
                    .setChatId(1)
                        .addAllTags(List.of())
            .build();


        stubFor(post(urlMatching("/bot[^/]+/getUpdates"))
            .willReturn(aResponse()
                .withStatus(200)
                .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .withBody("""
                            {
                              "ok": true,
                              "result": []
                            }
                            """)));

        stubFor(post(urlMatching("/bot[^/]+/sendMessage"))
            .willReturn(aResponse()
                .withStatus(200)
                .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .withBody("""
                            {
                                "ok" : true
                            }
                            """)));

        when(linkServiceBlockingStub.getLinks(chatIdRequest)).thenReturn(listLinksResponse);
        when(linkServiceBlockingStub.registerLink(addLinkRequest)).thenReturn(null);


        getLinksService.getLinks(1, null);

        String expectedCashedText = """
            https://github.com/spring-projects/spring-boot
            https://github.com/spring-projects/spring-boot2""";

        assertThat(stringValkeyTemplate.opsForValue().get("list_of_links::1")).contains(expectedCashedText);

        registerLinkService.registerLink(addLinkRequest, 1);
        assertThat(stringValkeyTemplate.opsForValue().get("list_of_links::1")).isNull();
    }

    @Test
    void checkNumberOfExternalRequestWithCash() {
        LinkResponse linkResponse1 = LinkResponse.newBuilder()
            .setId(1)
            .setUrl("https://github.com/spring-projects/spring-boot")
            .addAllTags(List.of("java", "spring", "framework"))
            .build();
        LinkResponse linkResponse2 = LinkResponse.newBuilder()
            .setId(2)
            .setUrl("https://github.com/spring-projects/spring-boot2")
            .addAllTags(List.of("help", "programming"))
            .build();
        ListLinksResponse listLinksResponse = ListLinksResponse.newBuilder()
            .addAllLinks(List.of(linkResponse1, linkResponse2))
            .setSize(2)
            .build();
        ChatIdRequest chatIdRequest = ChatIdRequest.newBuilder().setChatId(1).build();

        AddLinkRequest addLinkRequest = AddLinkRequest.newBuilder()
            .setLink("https://github.com/spring-projects/spring-boot3")
            .setChatId(1)
            .addAllTags(List.of())
            .build();


        stubFor(post(urlMatching("/bot[^/]+/getUpdates"))
            .willReturn(aResponse()
                .withStatus(200)
                .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .withBody("""
                            {
                              "ok": true,
                              "result": []
                            }
                            """)));

        stubFor(post(urlMatching("/bot[^/]+/sendMessage"))
            .willReturn(aResponse()
                .withStatus(200)
                .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .withBody("""
                            {
                                "ok" : true
                            }
                            """)));

        when(linkServiceBlockingStub.getLinks(chatIdRequest)).thenReturn(listLinksResponse);

        getLinksService.getLinks(1, null);
        getLinksService.getLinks(1, null);

        String expectedCashedText = """
            https://github.com/spring-projects/spring-boot
            https://github.com/spring-projects/spring-boot2""";

        assertThat(stringValkeyTemplate.opsForValue().get("list_of_links::1")).contains(expectedCashedText);
        verify(linkServiceBlockingStub, times(1)).getLinks(chatIdRequest);
    }
}
