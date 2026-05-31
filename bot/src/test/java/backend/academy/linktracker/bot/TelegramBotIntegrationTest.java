package backend.academy.linktracker.bot;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.containing;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.stubFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlMatching;
import static com.github.tomakehurst.wiremock.client.WireMock.verify;
import static com.github.tomakehurst.wiremock.stubbing.Scenario.STARTED;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

import backend.academy.linktracker.bot.repository.valkey.ValKeyContextRepository;
import backend.academy.linktracker.grpc.bot.BotServiceGrpc;
import backend.academy.linktracker.grpc.scrapper.ChatIdRequest;
import backend.academy.linktracker.grpc.scrapper.ChatServiceGrpc;
import backend.academy.linktracker.grpc.scrapper.LinkResponse;
import backend.academy.linktracker.grpc.scrapper.LinkServiceGrpc;
import backend.academy.linktracker.grpc.scrapper.ListLinksResponse;
import com.google.protobuf.Empty;
import io.github.ss_bhatt.testcontainers.valkey.ValkeyContainer;
import io.valkey.springframework.data.valkey.core.StringValkeyTemplate;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.assertj.core.api.WithAssertions;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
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
class TelegramBotIntegrationTest implements WithAssertions {
    @Autowired
    private BotServiceGrpc.BotServiceBlockingStub botServiceBlockingStub;

    @MockitoBean
    private ChatServiceGrpc.ChatServiceBlockingStub chatServiceBlockingStub;

    @MockitoBean
    private LinkServiceGrpc.LinkServiceBlockingStub linkServiceBlockingStub;

    @Autowired
    @Qualifier("valkeyRepository")
    private ValKeyContextRepository repository;

    @Autowired
    private static ValkeyContainer valkeyContainer;

    @Autowired
    private StringValkeyTemplate stringValkeyTemplate;

    @DynamicPropertySource
    static void overrideProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.valkey.host", () -> valkeyContainer.getHost());
        registry.add("spring.valkey.port", () -> valkeyContainer.getMappedPort(6379));
    }

    @BeforeEach
    void resetWireMock() {
        com.github.tomakehurst.wiremock.client.WireMock.resetAllRequests();
        com.github.tomakehurst.wiremock.client.WireMock.resetAllScenarios();
    }

    @AfterEach
    void resetValKey() {
        stringValkeyTemplate.delete("list_of_links::1");
    }

    @Test
    void checkStartCommand() throws InterruptedException {
        ChatIdRequest chatIdRequest = ChatIdRequest.newBuilder().setChatId(1).build();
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

        when(chatServiceBlockingStub.withDeadlineAfter(anyLong(), any(TimeUnit.class)))
                .thenReturn(chatServiceBlockingStub);
        when(chatServiceBlockingStub.registerChat(any(ChatIdRequest.class))).thenReturn(Empty.getDefaultInstance());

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
                                      "id": 5,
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

        String expectedText = "Cписок доступных команд:\n" + "Добавить к отслеживаемой ссылке новые теги: /add_tags\n"
                + "Отменить процесс добавления ссылки для отслеживания: /cancel\n"
                + "Список тегов определенной ссылки, в качестве второго параметра нужно передать ссылку: /tags\n"
                + "Список отслеживаемых ссылок, опциональный второй параметр - тег: /list\n"
                + "Удалить определенные теги, прикрепленные к заданной ссылки: /remove_tags\n"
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
                            .withRequestBody(containing("chat_id=5"))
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
                                      "id": 1,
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
                            .withRequestBody(containing("chat_id=1"))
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
                                      "id": 3,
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
                                      "id": 3,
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

        Awaitility.await()
                .atMost(5, TimeUnit.SECONDS)
                .pollInterval(100, TimeUnit.MILLISECONDS)
                .untilAsserted(() -> {
                    assertThat(repository.getContext(3).temporaryLink())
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
                                      "id": 1,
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
                                      "id": 1,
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

        String expectedText = "Введенный текст не является ссылкой, ведущей на github или stackoverflow";
        String encodedText =
                URLEncoder.encode(expectedText, StandardCharsets.UTF_8).replace("+", "%20");

        Awaitility.await()
                .atMost(15, TimeUnit.SECONDS)
                .pollInterval(100, TimeUnit.MILLISECONDS)
                .untilAsserted(() -> {
                    verify(postRequestedFor(urlMatching("/bot[^/]+/sendMessage"))
                            .withRequestBody(containing("chat_id=1"))
                            .withRequestBody(containing("text=" + encodedText)));
                });
    }

    @Test
    void checkListCommandBotTrackLinks() throws InterruptedException {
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
                                      "id": 1,
                                      "type": "private"
                                    },
                                    "date": 1234567890,
                                    "text": "/list"
                                  }
                                }
                              ]
                            }
                            """))
                .willSetStateTo("ScrapperResponseReceived"));

        when(linkServiceBlockingStub.withDeadlineAfter(anyLong(), any(TimeUnit.class)))
                .thenReturn(linkServiceBlockingStub);
        when(linkServiceBlockingStub.getLinks(any(ChatIdRequest.class))).thenReturn(listLinksResponse);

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
            https://github.com/spring-projects/spring-boot2""";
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
    void checkListCommandBotHaveNoLinks() throws InterruptedException {
        ListLinksResponse listLinksResponse =
                ListLinksResponse.newBuilder().addAllLinks(List.of()).setSize(2).build();
        ChatIdRequest chatIdRequest = ChatIdRequest.newBuilder().setChatId(1).build();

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
                                      "id": 1,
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

        when(linkServiceBlockingStub.withDeadlineAfter(anyLong(), any(TimeUnit.class)))
                .thenReturn(linkServiceBlockingStub);
        when(linkServiceBlockingStub.getLinks(chatIdRequest)).thenReturn(listLinksResponse);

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
                            .withRequestBody(containing("chat_id=1"))
                            .withRequestBody(containing("text=" + encodedText)));
                });
    }

    @Test
    void checkListCommandWithTagBotTrackLinks() throws InterruptedException {
        LinkResponse linkResponse1 = LinkResponse.newBuilder()
                .setId(1)
                .setUrl("https://github.com/spring-projects/spring-boot")
                .addAllTags(List.of("java", "spring", "framework"))
                .build();
        LinkResponse linkResponse2 = LinkResponse.newBuilder()
                .setId(1)
                .setUrl("https://github.com/spring-projects/spring-boot")
                .addAllTags(List.of("java", "programming"))
                .build();
        ListLinksResponse listLinksResponse = ListLinksResponse.newBuilder()
                .addAllLinks(List.of(linkResponse1, linkResponse2))
                .setSize(2)
                .build();
        ChatIdRequest chatIdRequest = ChatIdRequest.newBuilder().setChatId(1).build();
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
                                      "id": 1,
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

        when(linkServiceBlockingStub.withDeadlineAfter(anyLong(), any(TimeUnit.class)))
                .thenReturn(linkServiceBlockingStub);
        when(linkServiceBlockingStub.getLinks(chatIdRequest)).thenReturn(listLinksResponse);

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
                            .withRequestBody(containing("chat_id=1"))
                            .withRequestBody(containing("text=" + encodedText)));
                });
    }
}
