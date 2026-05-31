package backend.academy.linktracker.bot;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.containing;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.stubFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlMatching;
import static com.github.tomakehurst.wiremock.client.WireMock.verify;
import static com.github.tomakehurst.wiremock.stubbing.Scenario.STARTED;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.bot.service.handlers.implementation.core.TechnicalSenderCore;
import backend.academy.linktracker.grpc.bot.BotServiceGrpc;
import backend.academy.linktracker.grpc.scrapper.ChatIdRequest;
import backend.academy.linktracker.grpc.scrapper.ChatServiceGrpc;
import backend.academy.linktracker.grpc.scrapper.LinkServiceGrpc;
import com.google.protobuf.Empty;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.ss_bhatt.testcontainers.valkey.ValkeyContainer;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import io.valkey.springframework.data.valkey.core.StringValkeyTemplate;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;
import org.assertj.core.api.WithAssertions;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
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
@Import({TestConfig.class, TestcontainersConfiguration.class})
@PropertySource("classpath:application-test.yaml")
class FaultToleranceIntegrationTest implements WithAssertions {
    @Autowired
    private BotServiceGrpc.BotServiceBlockingStub botServiceBlockingStub;

    @Autowired
    private TechnicalSenderCore technicalSenderCore;

    @Autowired
    private CircuitBreakerRegistry circuitBreakerRegistry;

    @MockitoBean
    private LinkServiceGrpc.LinkServiceBlockingStub linkServiceBlockingStub;

    @Autowired
    private static ValkeyContainer valkeyContainer;

    @MockitoBean
    private ChatServiceGrpc.ChatServiceBlockingStub chatServiceBlockingStub;

    @Autowired
    private StringValkeyTemplate stringValkeyTemplate;

    @DynamicPropertySource
    static void overrideProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.valkey.host", () -> valkeyContainer.getHost());
        registry.add("spring.valkey.port", () -> valkeyContainer.getMappedPort(6379));
        registry.add("app.rate-limiter.max-time-to-request", () -> 5);
    }

    @BeforeEach
    void resetWireMock() {
        com.github.tomakehurst.wiremock.client.WireMock.resetAllRequests();
        com.github.tomakehurst.wiremock.client.WireMock.resetAllScenarios();
    }

    @AfterEach
    void resetValKey() {
        stringValkeyTemplate.delete("list_of_links::1");
        circuitBreakerRegistry.circuitBreaker("CircuitBreakerService").reset();
    }

    @Test
    void checkTimeoutException() throws InterruptedException {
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

        ChatIdRequest chatIdRequest = ChatIdRequest.newBuilder().setChatId(1).build();

        when(chatServiceBlockingStub.withDeadlineAfter(anyLong(), any(TimeUnit.class)))
                .thenReturn(chatServiceBlockingStub);
        when(chatServiceBlockingStub.registerChat(any(ChatIdRequest.class)))
                .thenThrow(new StatusRuntimeException(Status.DEADLINE_EXCEEDED));

        assertThrows(StatusRuntimeException.class, () -> technicalSenderCore.registerChat(chatIdRequest));
    }

    @Test
    void checkRetryAttemptsWhenExternalServiceHasTimeout() throws InterruptedException {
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

        ChatIdRequest chatIdRequest = ChatIdRequest.newBuilder().setChatId(1).build();

        when(chatServiceBlockingStub.withDeadlineAfter(anyLong(), any(TimeUnit.class)))
                .thenReturn(chatServiceBlockingStub);
        when(chatServiceBlockingStub.registerChat(any(ChatIdRequest.class)))
                .thenThrow(new StatusRuntimeException(Status.DEADLINE_EXCEEDED));

        assertThrows(StatusRuntimeException.class, () -> technicalSenderCore.registerChat(chatIdRequest));

        Mockito.verify(chatServiceBlockingStub, times(3)).registerChat(chatIdRequest);
    }

    @Test
    void checkRetryAttemptsWhenExternalServiceGiveResponse() throws InterruptedException {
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

        ChatIdRequest chatIdRequest = ChatIdRequest.newBuilder().setChatId(1).build();

        when(chatServiceBlockingStub.withDeadlineAfter(anyLong(), any(TimeUnit.class)))
                .thenReturn(chatServiceBlockingStub);
        when(chatServiceBlockingStub.registerChat(any(ChatIdRequest.class))).thenReturn(Empty.getDefaultInstance());

        technicalSenderCore.registerChat(chatIdRequest);

        Mockito.verify(chatServiceBlockingStub, times(1)).registerChat(chatIdRequest);
    }

    @Test
    void checkRetryIntervalsAdhereToExponentialBackoff() {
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

        ChatIdRequest chatIdRequest = ChatIdRequest.newBuilder().setChatId(1).build();
        final java.util.List<Long> callTimes = new java.util.ArrayList<>();

        when(chatServiceBlockingStub.withDeadlineAfter(anyLong(), any(TimeUnit.class)))
                .thenReturn(chatServiceBlockingStub);

        when(chatServiceBlockingStub.registerChat(any(ChatIdRequest.class))).thenAnswer(invocation -> {
            callTimes.add(System.currentTimeMillis());
            throw new StatusRuntimeException(Status.DEADLINE_EXCEEDED);
        });

        assertThrows(StatusRuntimeException.class, () -> technicalSenderCore.registerChat(chatIdRequest));

        Mockito.verify(chatServiceBlockingStub, times(3)).registerChat(chatIdRequest);

        long firstInterval = callTimes.get(1) - callTimes.get(0);
        long secondInterval = callTimes.get(2) - callTimes.get(1);
        long deltaMs = 150;

        assertThat(firstInterval).isCloseTo(1000L, within(deltaMs));
        assertThat(secondInterval).isCloseTo(2000L, within(deltaMs));
    }

    @Test
    void checkRateLimiter() {
        ChatIdRequest chatIdRequest = ChatIdRequest.newBuilder().setChatId(1).build();
        stubFor(post(urlMatching("/bot[^/]+/getUpdates"))
                .inScenario("SpamCommand")
                .whenScenarioStateIs(STARTED)
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("""
                            {
                              "ok": true,
                              "result": [
                                {
                                  "update_id": 1,
                                  "message": {
                                    "message_id": 1,
                                    "from": {
                                      "id": 1,
                                      "is_bot": false,
                                      "first_name": "Test",
                                      "username": "testuser"
                                    },
                                    "chat": {
                                      "id": 1,
                                      "type": "private"
                                    },
                                    "date": 1234567890,
                                    "text": "/start"
                                  }
                                }
                              ]
                            }
                            """))
                .willSetStateTo("Spam1"));

        stubFor(post(urlMatching("/bot[^/]+/getUpdates"))
                .inScenario("SpamCommand")
                .whenScenarioStateIs("Spam1")
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("""
                            {
                              "ok": true,
                              "result": [
                                {
                                  "update_id": 1,
                                  "message": {
                                    "message_id": 1,
                                    "from": {
                                      "id": 1,
                                      "is_bot": false,
                                      "first_name": "Test",
                                      "username": "testuser"
                                    },
                                    "chat": {
                                      "id": 1,
                                      "type": "private"
                                    },
                                    "date": 1234567890,
                                    "text": "/start"
                                  }
                                }
                              ]
                            }
                            """))
                .willSetStateTo("Spam2"));

        stubFor(post(urlMatching("/bot[^/]+/getUpdates"))
                .inScenario("SpamCommand")
                .whenScenarioStateIs("Spam2")
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("""
                            {
                              "ok": true,
                              "result": [
                                {
                                  "update_id": 1,
                                  "message": {
                                    "message_id": 1,
                                    "from": {
                                      "id": 1,
                                      "is_bot": false,
                                      "first_name": "Test",
                                      "username": "testuser"
                                    },
                                    "chat": {
                                      "id": 1,
                                      "type": "private"
                                    },
                                    "date": 1234567890,
                                    "text": "/start"
                                  }
                                }
                              ]
                            }
                            """))
                .willSetStateTo("Spam3"));

        stubFor(post(urlMatching("/bot[^/]+/getUpdates"))
                .inScenario("SpamCommand")
                .whenScenarioStateIs("Spam3")
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("""
                            {
                              "ok": true,
                              "result": [
                                {
                                  "update_id": 1,
                                  "message": {
                                    "message_id": 1,
                                    "from": {
                                      "id": 1,
                                      "is_bot": false,
                                      "first_name": "Test",
                                      "username": "testuser"
                                    },
                                    "chat": {
                                      "id": 1,
                                      "type": "private"
                                    },
                                    "date": 1234567890,
                                    "text": "/start"
                                  }
                                }
                              ]
                            }
                            """))
                .willSetStateTo("Spam4"));

        stubFor(post(urlMatching("/bot[^/]+/getUpdates"))
                .inScenario("SpamCommand")
                .whenScenarioStateIs("Spam4")
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("""
                            {
                              "ok": true,
                              "result": [
                                {
                                  "update_id": 1,
                                  "message": {
                                    "message_id": 1,
                                    "from": {
                                      "id": 1,
                                      "is_bot": false,
                                      "first_name": "Test",
                                      "username": "testuser"
                                    },
                                    "chat": {
                                      "id": 1,
                                      "type": "private"
                                    },
                                    "date": 1234567890,
                                    "text": "/start"
                                  }
                                }
                              ]
                            }
                            """))
                .willSetStateTo("Spam5"));

        stubFor(post(urlMatching("/bot[^/]+/getUpdates"))
                .inScenario("SpamCommand")
                .whenScenarioStateIs("Spam5")
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("""
                            {
                              "ok": true,
                              "result": [
                                {
                                  "update_id": 1,
                                  "message": {
                                    "message_id": 1,
                                    "from": {
                                      "id": 1,
                                      "is_bot": false,
                                      "first_name": "Test",
                                      "username": "testuser"
                                    },
                                    "chat": {
                                      "id": 1,
                                      "type": "private"
                                    },
                                    "date": 1234567890,
                                    "text": "/start"
                                  }
                                }
                              ]
                            }
                            """))
                .willSetStateTo("Spam6"));

        when(chatServiceBlockingStub.withDeadlineAfter(anyLong(), any(TimeUnit.class)))
                .thenReturn(chatServiceBlockingStub);
        when(chatServiceBlockingStub.registerChat(any(ChatIdRequest.class))).thenReturn(Empty.getDefaultInstance());

        stubFor(post(urlMatching("/bot[^/]+/getUpdates"))
                .inScenario("SpamCommand")
                .whenScenarioStateIs("Spam6")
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

        String expectedText = "Превышен лимит запросов, подождите некоторое время перед следующей отправкой";
        String encodedText =
                URLEncoder.encode(expectedText, StandardCharsets.UTF_8).replace("+", "%20");

        Awaitility.await()
                .atMost(5, TimeUnit.SECONDS)
                .pollInterval(100, TimeUnit.MILLISECONDS)
                .untilAsserted(() -> {
                    verify(postRequestedFor(urlMatching("/bot[^/]+/sendMessage"))
                            .withRequestBody(containing("chat_id=1"))
                            .withRequestBody(containing("text=" + encodedText)));
                });
    }

    @Test
    void checkOpenStateOfCircleBracket() throws InterruptedException {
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

        ChatIdRequest chatIdRequest = ChatIdRequest.newBuilder().setChatId(1).build();

        when(chatServiceBlockingStub.withDeadlineAfter(anyLong(), any(TimeUnit.class)))
                .thenReturn(chatServiceBlockingStub);
        when(chatServiceBlockingStub.registerChat(any(ChatIdRequest.class)))
                .thenThrow(new StatusRuntimeException(Status.DEADLINE_EXCEEDED));

        for (int i = 0; i < 5; i++) {
            assertThrows(StatusRuntimeException.class, () -> technicalSenderCore.registerChat(chatIdRequest));
        }
        assertThrows(CallNotPermittedException.class, () -> technicalSenderCore.registerChat(chatIdRequest));
    }

    @Test
    void checkTransferToCloseStateOfCircleBracketFromOpen() throws InterruptedException {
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

        ChatIdRequest chatIdRequest = ChatIdRequest.newBuilder().setChatId(1).build();

        when(chatServiceBlockingStub.withDeadlineAfter(anyLong(), any(TimeUnit.class)))
                .thenReturn(chatServiceBlockingStub);
        when(chatServiceBlockingStub.registerChat(any(ChatIdRequest.class)))
                .thenThrow(new StatusRuntimeException(Status.DEADLINE_EXCEEDED));

        for (int i = 0; i < 5; i++) {
            assertThrows(StatusRuntimeException.class, () -> technicalSenderCore.registerChat(chatIdRequest));
        }
        assertThrows(CallNotPermittedException.class, () -> technicalSenderCore.registerChat(chatIdRequest));

        Thread.sleep(5000);
        when(chatServiceBlockingStub.registerChat(any(ChatIdRequest.class))).thenReturn(Empty.getDefaultInstance());
        assertDoesNotThrow(() -> technicalSenderCore.registerChat(chatIdRequest));
    }
}
