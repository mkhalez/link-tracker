package backend.academy.linktracker.bot;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.containing;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.equalToJson;
import static com.github.tomakehurst.wiremock.client.WireMock.matchingJsonPath;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.stubFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlMatching;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathTemplate;
import static com.github.tomakehurst.wiremock.client.WireMock.verify;
import static com.github.tomakehurst.wiremock.stubbing.Scenario.STARTED;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import backend.academy.linktracker.bot.properties.TelegramProperties;
import backend.academy.linktracker.bot.service.BotListener;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.model.Message;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.model.User;
import com.pengrad.telegrambot.request.GetUpdates;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import org.assertj.core.api.WithAssertions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.wiremock.spring.EnableWireMock;
import org.awaitility.Awaitility;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("test")
@EnableWireMock
class TelegramBotIntegrationTest implements WithAssertions {

    @Autowired
    TelegramBot telegramBot;

    @Autowired
    TelegramProperties telegramProperties;

    @Autowired
    BotListener botListener;


    @BeforeEach
    void resetWireMock() {
        com.github.tomakehurst.wiremock.client.WireMock.resetAllRequests();
        com.github.tomakehurst.wiremock.client.WireMock.resetAllScenarios();
    }

    @Test
    void checkStartCommand() throws InterruptedException{
        stubFor(post(urlMatching("/bot[^/]+/getUpdates"))
                .inScenario("StartCommandScenario")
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
                .willSetStateTo("CommandReceived"));

        stubFor(post(urlMatching("/bot[^/]+/getUpdates"))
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

        stubFor(post(urlMatching("/bot[^/]+/sendMessage"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("""
                            {
                                "ok" : true
                            }
                            """)));

        String expectedText = "Добро пожаловать! Используйте /help, чтобы посмотреть доступные команды.";
        String encodedText = URLEncoder.encode(expectedText, StandardCharsets.UTF_8)
            .replace("+", "%20");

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
        void checkHelpCommand() throws InterruptedException{
            stubFor(post(urlMatching("/bot[^/]+/getUpdates"))
                    .inScenario("HelpCommandScenario")
                    .whenScenarioStateIs(STARTED)
                    .willReturn(aResponse()
                            .withStatus(200)
                            .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                            .withBody("""
                                {
                                  "ok": true,
                                  "result": [
                                    {
                                      "update_id": 2,
                                      "message": {
                                        "message_id": 2,
                                        "from": {
                                          "id": 2,
                                          "is_bot": false,
                                          "first_name": "Test",
                                          "username": "testuser"
                                        },
                                        "chat": {
                                          "id": 2,
                                          "type": "private"
                                        },
                                        "date": 1234567890,
                                        "text": "/help"
                                      }
                                    }
                                  ]
                                }
                                """))
                    .willSetStateTo("CommandReceived"));

            stubFor(post(urlMatching("/bot[^/]+/getUpdates"))
                    .inScenario("HelpCommandScenario")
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

            stubFor(post(urlMatching("/bot[^/]+/sendMessage"))
                    .willReturn(aResponse()
                            .withStatus(200)
                            .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                            .withBody("""
                                {
                                    "ok" : true
                                }
                                """)));

            String expectedText = "Cписок доступных команд:\n" +
                "Начать работу с ботом: /start\n" +
                "Получать список доступных команд: /help";
            String encodedText = URLEncoder.encode(expectedText, StandardCharsets.UTF_8)
                .replace("+", "%20");

            Awaitility.await()
                .atMost(5, TimeUnit.SECONDS)
                .pollInterval(100, TimeUnit.MILLISECONDS)
                .untilAsserted(() -> {
                    verify(postRequestedFor(urlMatching("/bot[^/]+/sendMessage"))
                        .withRequestBody(containing("chat_id=2"))
                        .withRequestBody(containing("text=" + encodedText)));
                });
        }

    @Test
    void checkUndefinedCommand() throws InterruptedException{
        stubFor(post(urlMatching("/bot[^/]+/getUpdates"))
            .inScenario("UndefinedCommandScenario")
            .whenScenarioStateIs(STARTED)
            .willReturn(aResponse()
                .withStatus(200)
                .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .withBody("""
                            {
                              "ok": true,
                              "result": [
                                {
                                  "update_id": 3,
                                  "message": {
                                    "message_id": 1,
                                    "from": {
                                      "id": 3,
                                      "is_bot": false,
                                      "first_name": "Test",
                                      "username": "testuser"
                                    },
                                    "chat": {
                                      "id": 3,
                                      "type": "private"
                                    },
                                    "date": 1234567890,
                                    "text": "/undefinded"
                                  }
                                }
                              ]
                            }
                            """))
            .willSetStateTo("CommandReceived"));

        stubFor(post(urlMatching("/bot[^/]+/getUpdates"))
            .inScenario("UndefinedCommandScenario")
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

        stubFor(post(urlMatching("/bot[^/]+/sendMessage"))
            .willReturn(aResponse()
                .withStatus(200)
                .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .withBody("""
                            {
                                "ok" : true
                            }
                            """)));

        String expectedText = "Неизвестная команда. Воспользуйтесь /help, чтобы посмотреть список доступных команд.";
        String encodedText = URLEncoder.encode(expectedText, StandardCharsets.UTF_8)
            .replace("+", "%20");

        Awaitility.await()
            .atMost(5, TimeUnit.SECONDS)
            .pollInterval(100, TimeUnit.MILLISECONDS)
            .untilAsserted(() -> {
                verify(postRequestedFor(urlMatching("/bot[^/]+/sendMessage"))
                    .withRequestBody(containing("chat_id=3"))
                    .withRequestBody(containing("text=" + encodedText)));
            });
    }

}
