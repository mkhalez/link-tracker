package backend.academy.linktracker.bot;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.stubFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlMatching;
import static org.assertj.core.api.Assertions.assertThat;

import backend.academy.linktracker.grpc.bot.BatchLinkUpdate;
import backend.academy.linktracker.grpc.bot.BotServiceGrpc;
import backend.academy.linktracker.grpc.bot.LinkUpdate;
import com.github.tomakehurst.wiremock.client.WireMock;
import com.google.protobuf.Empty;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.PropertySource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.wiremock.spring.EnableWireMock;

@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
@Import(TestConfig.class)
@EnableWireMock
@PropertySource("classpath:application-test.yaml")
public class BlackBoxIntegrationTest {
    @Autowired
    private BotServiceGrpc.BotServiceBlockingStub botServiceBlockingStub;

    @Test
    void checkResponseOnUpdate() {
        stubFor(WireMock.post(urlMatching("/bot[^/]+/getUpdates"))
                .inScenario("StartCommandScenario")
                .whenScenarioStateIs("CommandReceived")
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("""
                            {
                              "ok": true,
                              "result": []
                            }
                            """)));

        stubFor(WireMock.post(urlMatching("/bot[^/]+/sendMessage"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("""
                            {
                                "ok" : true
                            }
                            """)));

        LinkUpdate linkUpdate = LinkUpdate.newBuilder()
                .setTitle("title")
                .setUserName("someone")
                .setDescriptionPreview("something")
                .setTypeOfEvent("issue")
                .build();

        BatchLinkUpdate batchLinkUpdate = BatchLinkUpdate.newBuilder()
                .setId(1)
                .setUrl("https://github.com/mkhalez/testbot/")
                .addAllTgChatIds(new ArrayList<>())
                .addAllUpdates(List.of(linkUpdate))
                .build();

        var result = botServiceBlockingStub.updateBot(batchLinkUpdate);
        assertThat(result).isInstanceOf(Empty.getDefaultInstance().getClass());
    }
}
