package backend.academy.linktracker.bot;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.containing;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.stubFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlMatching;
import static com.github.tomakehurst.wiremock.client.WireMock.verify;
import static com.github.tomakehurst.wiremock.stubbing.Scenario.STARTED;

import backend.academy.linktracker.bot.domain.repositories.ContextRepository;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;
import org.assertj.core.api.WithAssertions;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.BeforeEach;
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
class TelegramBotIntegrationTest implements WithAssertions {
    @Autowired
    ContextRepository repository;

    @BeforeEach
    void resetWireMock() {
        com.github.tomakehurst.wiremock.client.WireMock.resetAllRequests();
        com.github.tomakehurst.wiremock.client.WireMock.resetAllScenarios();
    }

    @Test
    void checkStartCommand() throws InterruptedException {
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

        stubFor(post(urlMatching("/tg-chat/1"))
                .inScenario("StartCommandScenario")
                .whenScenarioStateIs("CommandReceived")
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE))
                .willSetStateTo("ScrapperResponseReceived"));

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
    void checkHelpCommand() throws InterruptedException {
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

        String expectedText =
                "Cписок доступных команд:\n" + "Отменить процесс добавления ссылки для отслеживания: /cancel\n"
                        + "Список отслеживаемых ссылок, опциональный второй параметр - тег: /list\n"
                        + "Начать работу с ботом: /start\n"
                        + "Начать отслеживание ссылки: /track\n"
                        + "Удалить отслеживаемую ссылку: /untrack\n"
                        + "Получать список доступных команд: /help";
        String encodedText =
                URLEncoder.encode(expectedText, StandardCharsets.UTF_8).replace("+", "%20");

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
    void checkUndefinedCommand() throws InterruptedException {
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
        String encodedText =
                URLEncoder.encode(expectedText, StandardCharsets.UTF_8).replace("+", "%20");

        Awaitility.await()
                .atMost(5, TimeUnit.SECONDS)
                .pollInterval(100, TimeUnit.MILLISECONDS)
                .untilAsserted(() -> {
                    verify(postRequestedFor(urlMatching("/bot[^/]+/sendMessage"))
                            .withRequestBody(containing("chat_id=3"))
                            .withRequestBody(containing("text=" + encodedText)));
                });
    }

    @Test
    void checkTrackCommandToSave() throws InterruptedException {
        stubFor(post(urlMatching("/bot[^/]+/getUpdates"))
                .inScenario("TrackCommandScenario")
                .whenScenarioStateIs(STARTED)
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("""
                            {
                              "ok": true,
                              "result": [
                                {
                                  "update_id": 4,
                                  "message": {
                                    "message_id": 5,
                                    "from": {
                                      "id": 1,
                                      "is_bot": false,
                                      "first_name": "Test",
                                      "username": "testuser"
                                    },
                                    "chat": {
                                      "id": 4,
                                      "type": "private"
                                    },
                                    "date": 1234567890,
                                    "text": "/track"
                                  }
                                }
                              ]
                            }
                            """))
                .willSetStateTo("CommandReceived"));

        stubFor(post(urlMatching("/bot[^/]+/getUpdates"))
                .inScenario("TrackCommandScenario")
                .whenScenarioStateIs("CommandReceived")
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("""
                            {
                              "ok": true,
                              "result": [
                                {
                                  "update_id": 4,
                                  "message": {
                                    "message_id": 4,
                                    "from": {
                                      "id": 1,
                                      "is_bot": false,
                                      "first_name": "Test",
                                      "username": "testuser"
                                    },
                                    "chat": {
                                      "id": 4,
                                      "type": "private"
                                    },
                                    "date": 1234567890,
                                    "text": "https://stackoverflow.com/questions/26045193/how-to-get-stack-overflow-request-key"
                                  }
                                }
                              ]
                            }
                            """))
                .willSetStateTo("LinkReceived"));

        stubFor(post(urlMatching("/bot[^/]+/getUpdates"))
                .inScenario("TrackCommandScenario")
                .whenScenarioStateIs("LinkReceived")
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
        String encodedText =
                URLEncoder.encode(expectedText, StandardCharsets.UTF_8).replace("+", "%20");

        Awaitility.await()
                .atMost(5, TimeUnit.SECONDS)
                .pollInterval(100, TimeUnit.MILLISECONDS)
                .untilAsserted(() -> {
                    assertThat(repository.getContext(4).temporaryLink())
                            .isEqualTo(
                                    new URI(
                                            "https://stackoverflow.com/questions/26045193/how-to-get-stack-overflow-request-key"));
                });
    }

    @Test
    void checkTrackCommandWithIncorrectLink() throws InterruptedException {

        stubFor(post(urlMatching("/bot[^/]+/getUpdates"))
                .inScenario("TrackCommandWithIncorrectLinkScenario")
                .whenScenarioStateIs(STARTED)
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("""
                            {
                              "ok": true,
                              "result": [
                                {
                                  "update_id": 50,
                                  "message": {
                                    "message_id": 5,
                                    "from": {
                                      "id": 5,
                                      "is_bot": false,
                                      "first_name": "Test",
                                      "username": "testuser"
                                    },
                                    "chat": {
                                      "id": 5,
                                      "type": "private"
                                    },
                                    "date": 1234567890,
                                    "text": "/track"
                                  }
                                }
                              ]
                            }
                            """))
                .willSetStateTo("CommandReceived"));

        stubFor(post(urlMatching("/bot[^/]+/getUpdates"))
                .inScenario("TrackCommandWithIncorrectLinkScenario")
                .whenScenarioStateIs("CommandReceived")
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("""
                            {
                              "ok": true,
                              "result": [
                                {
                                  "update_id": 51,
                                  "message": {
                                    "message_id": 4,
                                    "from": {
                                      "id": 5,
                                      "is_bot": false,
                                      "first_name": "Test",
                                      "username": "testuser"
                                    },
                                    "chat": {
                                      "id": 5,
                                      "type": "private"
                                    },
                                    "date": 1234567890,
                                    "text": "dsbdhdhs"
                                  }
                                }
                              ]
                            }
                            """))
                .willSetStateTo("LinkReceived"));

        stubFor(post(urlMatching("/bot[^/]+/getUpdates"))
                .inScenario("TrackCommandWithIncorrectLinkScenario")
                .whenScenarioStateIs("LinkReceived")
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("""
                            {
                              "ok": true,
                              "result": [
                                {
                                  "update_id": 52,
                                  "message": {
                                    "message_id": 7,
                                    "from": {
                                      "id": 5,
                                      "is_bot": false,
                                      "first_name": "Test",
                                      "username": "testuser"
                                    },
                                    "chat": {
                                      "id": 5,
                                      "type": "private"
                                    },
                                    "date": 1234567890,
                                    "text": "*"
                                  }
                                }
                              ]
                            }
                            """))
                .willSetStateTo("TagsReceived"));

        stubFor(post(urlMatching("/links"))
                .inScenario("TrackCommandWithIncorrectLinkScenario")
                .whenScenarioStateIs("TagsReceived")
                .willReturn(aResponse()
                        .withStatus(400)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("""
                            {
                              "description": "Введенный текст не является ссылкой от github или stackoverflow",
                              "code": "400",
                              "exceptionName": "IllegalArgumentException",
                              "exceptionMessage": "Ссылка невалидна",
                              "stacktrace": []
                            }
                            """))
                .willSetStateTo("ScrapperResponseReceived"));

        stubFor(post(urlMatching("/bot[^/]+/getUpdates"))
                .inScenario("TrackCommandWithIncorrectLinkScenario")
                .whenScenarioStateIs("ScrapperResponseReceived")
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

        String expectedText = "Введенный текст не является ссылкой от github или stackoverflow";
        String encodedText =
                URLEncoder.encode(expectedText, StandardCharsets.UTF_8).replace("+", "%20");

        Awaitility.await()
                .atMost(5, TimeUnit.SECONDS)
                .pollInterval(100, TimeUnit.MILLISECONDS)
                .untilAsserted(() -> {
                    verify(postRequestedFor(urlMatching("/bot[^/]+/sendMessage"))
                            .withRequestBody(containing("chat_id=5"))
                            .withRequestBody(containing("text=" + encodedText)));
                });
    }

    @Test
    void checkCommandTrackDublicateLink() throws InterruptedException {

        stubFor(post(urlMatching("/bot[^/]+/getUpdates"))
                .inScenario("TrackCommandWithIncorrectLinkScenario")
                .whenScenarioStateIs(STARTED)
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("""
                            {
                              "ok": true,
                              "result": [
                                {
                                  "update_id": 50,
                                  "message": {
                                    "message_id": 5,
                                    "from": {
                                      "id": 5,
                                      "is_bot": false,
                                      "first_name": "Test",
                                      "username": "testuser"
                                    },
                                    "chat": {
                                      "id": 5,
                                      "type": "private"
                                    },
                                    "date": 1234567890,
                                    "text": "/track"
                                  }
                                }
                              ]
                            }
                            """))
                .willSetStateTo("CommandReceived"));

        stubFor(post(urlMatching("/bot[^/]+/getUpdates"))
                .inScenario("TrackCommandWithIncorrectLinkScenario")
                .whenScenarioStateIs("CommandReceived")
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("""
                            {
                              "ok": true,
                              "result": [
                                {
                                  "update_id": 51,
                                  "message": {
                                    "message_id": 4,
                                    "from": {
                                      "id": 5,
                                      "is_bot": false,
                                      "first_name": "Test",
                                      "username": "testuser"
                                    },
                                    "chat": {
                                      "id": 5,
                                      "type": "private"
                                    },
                                    "date": 1234567890,
                                    "text": "https://github.com/mkhalez/testbot"
                                  }
                                }
                              ]
                            }
                            """))
                .willSetStateTo("LinkReceived"));

        stubFor(post(urlMatching("/bot[^/]+/getUpdates"))
                .inScenario("TrackCommandWithIncorrectLinkScenario")
                .whenScenarioStateIs("LinkReceived")
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("""
                            {
                              "ok": true,
                              "result": [
                                {
                                  "update_id": 52,
                                  "message": {
                                    "message_id": 7,
                                    "from": {
                                      "id": 5,
                                      "is_bot": false,
                                      "first_name": "Test",
                                      "username": "testuser"
                                    },
                                    "chat": {
                                      "id": 5,
                                      "type": "private"
                                    },
                                    "date": 1234567890,
                                    "text": "*"
                                  }
                                }
                              ]
                            }
                            """))
                .willSetStateTo("TagsReceived"));

        stubFor(post(urlMatching("/links"))
                .inScenario("TrackCommandWithIncorrectLinkScenario")
                .whenScenarioStateIs("TagsReceived")
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("""
                            {
                              "id": "5",
                              "url": "https://github.com/mkhalez/testbot",
                              "tags": []
                            }
                            """))
                .willSetStateTo("ScrapperResponseReceived"));

        stubFor(post(urlMatching("/bot[^/]+/sendMessage"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("""
                            {
                                "ok" : true
                            }
                            """)));

        stubFor(post(urlMatching("/bot[^/]+/getUpdates"))
                .inScenario("TrackCommandWithIncorrectLinkScenario")
                .whenScenarioStateIs("ScrapperResponseReceived")
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("""
                            {
                              "ok": true,
                              "result": [
                                {
                                  "update_id": 52,
                                  "message": {
                                    "message_id": 5,
                                    "from": {
                                      "id": 5,
                                      "is_bot": false,
                                      "first_name": "Test",
                                      "username": "testuser"
                                    },
                                    "chat": {
                                      "id": 5,
                                      "type": "private"
                                    },
                                    "date": 1234567890,
                                    "text": "/track"
                                  }
                                }
                              ]
                            }
                            """))
                .willSetStateTo("CommandReceived2"));

        stubFor(post(urlMatching("/bot[^/]+/getUpdates"))
                .inScenario("TrackCommandWithIncorrectLinkScenario")
                .whenScenarioStateIs("CommandReceived2")
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("""
                            {
                              "ok": true,
                              "result": [
                                {
                                  "update_id": 53,
                                  "message": {
                                    "message_id": 4,
                                    "from": {
                                      "id": 5,
                                      "is_bot": false,
                                      "first_name": "Test",
                                      "username": "testuser"
                                    },
                                    "chat": {
                                      "id": 5,
                                      "type": "private"
                                    },
                                    "date": 1234567890,
                                    "text": "https://github.com/mkhalez/testbot"
                                  }
                                }
                              ]
                            }
                            """))
                .willSetStateTo("LinkReceived2"));

        stubFor(post(urlMatching("/bot[^/]+/getUpdates"))
                .inScenario("TrackCommandWithIncorrectLinkScenario")
                .whenScenarioStateIs("LinkReceived2")
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("""
                            {
                              "ok": true,
                              "result": [
                                {
                                  "update_id": 56,
                                  "message": {
                                    "message_id": 7,
                                    "from": {
                                      "id": 5,
                                      "is_bot": false,
                                      "first_name": "Test",
                                      "username": "testuser"
                                    },
                                    "chat": {
                                      "id": 5,
                                      "type": "private"
                                    },
                                    "date": 1234567890,
                                    "text": "*"
                                  }
                                }
                              ]
                            }
                            """))
                .willSetStateTo("TagsReceived2"));

        stubFor(post(urlMatching("/links"))
                .inScenario("TrackCommandWithIncorrectLinkScenario")
                .whenScenarioStateIs("TagsReceived2")
                .willReturn(aResponse()
                        .withStatus(409)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("""
                            {
                                          "description": "Ссылка уже отслеживается",
                                          "code": "409",
                                          "exceptionName": "ScrapperControllerException",
                                          "exceptionMessage": "Ссылка уже отслеживается",
                                          "stacktrace": []
                            }
                            """))
                .willSetStateTo("ScrapperResponseReceived2"));

        stubFor(post(urlMatching("/bot[^/]+/getUpdates"))
                .inScenario("TrackCommandWithIncorrectLinkScenario")
                .whenScenarioStateIs("ScrapperResponseReceived2")
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("""
                            {
                              "ok": true,
                              "result": []
                            }
                            """)));

        String expectedText = "Ссылка уже отслеживается";
        String encodedText =
                URLEncoder.encode(expectedText, StandardCharsets.UTF_8).replace("+", "%20");

        Awaitility.await()
                .atMost(5, TimeUnit.SECONDS)
                .pollInterval(100, TimeUnit.MILLISECONDS)
                .untilAsserted(() -> {
                    verify(postRequestedFor(urlMatching("/bot[^/]+/sendMessage"))
                            .withRequestBody(containing("chat_id=5"))
                            .withRequestBody(containing("text=" + encodedText)));
                });
    }

    @Test
    void checkListCommandBotTrackLinks() throws InterruptedException {

        stubFor(post(urlMatching("/bot[^/]+/getUpdates"))
                .inScenario("CheckListCommandBotTrackLinks")
                .whenScenarioStateIs(STARTED)
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("""
                            {
                              "ok": true,
                              "result": [
                                {
                                  "update_id": 50,
                                  "message": {
                                    "message_id": 5,
                                    "from": {
                                      "id": 5,
                                      "is_bot": false,
                                      "first_name": "Test",
                                      "username": "testuser"
                                    },
                                    "chat": {
                                      "id": 5,
                                      "type": "private"
                                    },
                                    "date": 1234567890,
                                    "text": "/list"
                                  }
                                }
                              ]
                            }
                            """))
                .willSetStateTo("CommandReceived"));

        stubFor(get(urlMatching("/links"))
                .inScenario("CheckListCommandBotTrackLinks")
                .whenScenarioStateIs("CommandReceived")
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("""
                            {
                                  "links": [
                                    {
                                      "id": 1,
                                      "url": "https://github.com/spring-projects/spring-boot",
                                      "tags": ["java", "spring", "framework"]
                                    },
                                    {
                                      "id": 2,
                                      "url": "https://stackoverflow.com",
                                      "tags": ["help", "programming"]
                                    }
                                  ],
                                  "size": 2
                                }
                            """))
                .willSetStateTo("ScrapperResponseReceived"));

        stubFor(post(urlMatching("/bot[^/]+/getUpdates"))
                .inScenario("CheckListCommandBotTrackLinks")
                .whenScenarioStateIs("ScrapperResponseReceived")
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

        String expectedText = """
            Список отслеживаемых ссылок:
            https://github.com/spring-projects/spring-boot
            https://stackoverflow.com""";
        String encodedText =
                URLEncoder.encode(expectedText, StandardCharsets.UTF_8).replace("+", "%20");

        Awaitility.await()
                .atMost(5, TimeUnit.SECONDS)
                .pollInterval(100, TimeUnit.MILLISECONDS)
                .untilAsserted(() -> {
                    verify(postRequestedFor(urlMatching("/bot[^/]+/sendMessage"))
                            .withRequestBody(containing("chat_id=5"))
                            .withRequestBody(containing("text=" + encodedText)));
                });
    }

    @Test
    void checkListCommandBotHaveNoLinks() throws InterruptedException {

        stubFor(post(urlMatching("/bot[^/]+/getUpdates"))
                .inScenario("checkListCommandBotHaveNoLinks")
                .whenScenarioStateIs(STARTED)
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("""
                            {
                              "ok": true,
                              "result": [
                                {
                                  "update_id": 50,
                                  "message": {
                                    "message_id": 5,
                                    "from": {
                                      "id": 5,
                                      "is_bot": false,
                                      "first_name": "Test",
                                      "username": "testuser"
                                    },
                                    "chat": {
                                      "id": 5,
                                      "type": "private"
                                    },
                                    "date": 1234567890,
                                    "text": "/list"
                                  }
                                }
                              ]
                            }
                            """))
                .willSetStateTo("CommandReceived"));

        stubFor(get(urlMatching("/links"))
                .inScenario("checkListCommandBotHaveNoLinks")
                .whenScenarioStateIs("CommandReceived")
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("""
                            {
                                  "links": [],
                                  "size": 0
                                }
                            """))
                .willSetStateTo("ScrapperResponseReceived"));

        stubFor(post(urlMatching("/bot[^/]+/getUpdates"))
                .inScenario("checkListCommandBotHaveNoLinks")
                .whenScenarioStateIs("ScrapperResponseReceived")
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

        String expectedText = "Список отслеживаемых ссылок пуст";
        String encodedText =
                URLEncoder.encode(expectedText, StandardCharsets.UTF_8).replace("+", "%20");

        Awaitility.await()
                .atMost(5, TimeUnit.SECONDS)
                .pollInterval(100, TimeUnit.MILLISECONDS)
                .untilAsserted(() -> {
                    verify(postRequestedFor(urlMatching("/bot[^/]+/sendMessage"))
                            .withRequestBody(containing("chat_id=5"))
                            .withRequestBody(containing("text=" + encodedText)));
                });
    }

    @Test
    void checkListCommandWithTagBotTrackLinks() throws InterruptedException {

        stubFor(post(urlMatching("/bot[^/]+/getUpdates"))
                .inScenario("checkListCommandWithTagBotTrackLinks")
                .whenScenarioStateIs(STARTED)
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("""
                            {
                              "ok": true,
                              "result": [
                                {
                                  "update_id": 50,
                                  "message": {
                                    "message_id": 5,
                                    "from": {
                                      "id": 5,
                                      "is_bot": false,
                                      "first_name": "Test",
                                      "username": "testuser"
                                    },
                                    "chat": {
                                      "id": 5,
                                      "type": "private"
                                    },
                                    "date": 1234567890,
                                    "text": "/list spring"
                                  }
                                }
                              ]
                            }
                            """))
                .willSetStateTo("CommandReceived"));

        stubFor(get(urlMatching("/links"))
                .inScenario("checkListCommandWithTagBotTrackLinks")
                .whenScenarioStateIs("CommandReceived")
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .withBody("""
                            {
                                  "links": [
                                    {
                                      "id": 1,
                                      "url": "https://github.com/spring-projects/spring-boot",
                                      "tags": ["java", "spring", "framework"]
                                    },
                                    {
                                      "id": 2,
                                      "url": "https://stackoverflow.com",
                                      "tags": ["help", "programming"]
                                    }
                                  ],
                                  "size": 2
                                }
                            """))
                .willSetStateTo("ScrapperResponseReceived"));

        stubFor(post(urlMatching("/bot[^/]+/getUpdates"))
                .inScenario("checkListCommandWithTagBotTrackLinks")
                .whenScenarioStateIs("ScrapperResponseReceived")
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

        String expectedText = """
            Список отслеживаемых ссылок:
            https://github.com/spring-projects/spring-boot""";
        String encodedText =
                URLEncoder.encode(expectedText, StandardCharsets.UTF_8).replace("+", "%20");

        Awaitility.await()
                .atMost(5, TimeUnit.SECONDS)
                .pollInterval(100, TimeUnit.MILLISECONDS)
                .untilAsserted(() -> {
                    verify(postRequestedFor(urlMatching("/bot[^/]+/sendMessage"))
                            .withRequestBody(containing("chat_id=5"))
                            .withRequestBody(containing("text=" + encodedText)));
                });
    }
}
