package backend.academy.linktracker.bot;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.stubFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlMatching;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.bot.infrastructure.dto.ValKeyLinkDto;
import backend.academy.linktracker.bot.service.handlers.implementation.sender.LinksClientService;
import backend.academy.linktracker.bot.service.handlers.implementation.sender.without.client.side.caching.LinksServiceWithoutClientCaching;
import backend.academy.linktracker.grpc.scrapper.AddLinkRequest;
import backend.academy.linktracker.grpc.scrapper.ChatIdRequest;
import backend.academy.linktracker.grpc.scrapper.LinkResponse;
import backend.academy.linktracker.grpc.scrapper.LinkServiceGrpc;
import backend.academy.linktracker.grpc.scrapper.ListLinksResponse;
import glide.api.GlideClient;
import io.github.ss_bhatt.testcontainers.valkey.ValkeyContainer;
import io.valkey.springframework.data.valkey.core.StringValkeyTemplate;
import java.util.List;
import java.util.concurrent.TimeUnit;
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
    private LinksServiceWithoutClientCaching getLinksService;

    @Autowired
    private LinksClientService linksClientService;

    @Autowired
    private GlideClient glideClient;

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

        when(linkServiceBlockingStub.withDeadlineAfter(anyLong(), any(TimeUnit.class)))
                .thenReturn(linkServiceBlockingStub);
        when(linkServiceBlockingStub.getLinks(chatIdRequest)).thenReturn(listLinksResponse);
        when(linkServiceBlockingStub.registerLink(addLinkRequest)).thenReturn(null);

        getLinksService.getLinks(1, null);

        String expectedCashedText = """
            https://github.com/spring-projects/spring-boot
            https://github.com/spring-projects/spring-boot2""";

        linksClientService.registerLink(addLinkRequest, 1);
        try {
            assertThat(glideClient.get("list_of_links::1").get()).isNull();
        } catch (Exception e) {
            throw new RuntimeException("fail to get info from valkey", e);
        }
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

        when(linkServiceBlockingStub.withDeadlineAfter(anyLong(), any(TimeUnit.class)))
                .thenReturn(linkServiceBlockingStub);
        when(linkServiceBlockingStub.getLinks(chatIdRequest)).thenReturn(listLinksResponse);

        getLinksService.getLinks(1, null);
        getLinksService.getLinks(1, null);

        String expectedCashedText = """
            https://github.com/spring-projects/spring-boot
            https://github.com/spring-projects/spring-boot2""";

        var valKeyLinks = linksClientService.getLinks(1, null);

        assertThat(valKeyLinks)
                .hasSize(2)
                .extracting(ValKeyLinkDto::getLink)
                .containsExactlyInAnyOrder(
                        "https://github.com/spring-projects/spring-boot",
                        "https://github.com/spring-projects/spring-boot2");

        verify(linkServiceBlockingStub, times(1)).getLinks(chatIdRequest);
    }
}
