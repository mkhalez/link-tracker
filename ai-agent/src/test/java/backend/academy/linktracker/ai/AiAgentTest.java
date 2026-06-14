package backend.academy.linktracker.ai;

import backend.academy.linktracker.ai.clients.HuggingFaceClient;
import backend.academy.linktracker.ai.clients.dto.ChoiceResponse;
import backend.academy.linktracker.ai.clients.dto.HuggingFaceRequest;
import backend.academy.linktracker.ai.clients.dto.HuggingFaceResponse;
import backend.academy.linktracker.ai.clients.dto.MessageResponse;
import backend.academy.linktracker.ai.properties.FilteringProperties;
import backend.academy.linktracker.ai.properties.SummarizationProperties;
import backend.academy.linktracker.ai.services.MessageProcessor;
import backend.academy.linktracker.ai.services.implementation.Filter;
import backend.academy.linktracker.ai.services.implementation.Summarizator;
import backend.academy.linktracker.infrastructure.avro.BatchLinkUpdateAvro;
import backend.academy.linktracker.infrastructure.avro.LinkUpdateAvro;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.PropertySource;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.wiremock.spring.EnableWireMock;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
public class AiAgentTest {
    @Mock
    HuggingFaceClient huggingFaceClient;

    Filter filter;

    @BeforeEach
    void setUpDeterministicAiResponse() {
        FilteringProperties filteringProperties = new FilteringProperties(
            Set.of("spam", "ads", "promo"),
            Set.of("bot-user"),
            5
        );

        SummarizationProperties summarizationProperties = new SummarizationProperties(
            10,
            "test.com",
            "test-token",
            "prompt",
            "model",
            2000
        );

        var response = new HuggingFaceResponse("1",
            new ArrayList<>(
                List.of(new ChoiceResponse(new MessageResponse("content", "reasoning", "mega brain")))),
            OffsetDateTime.now(),
            "model");

        Mockito.lenient().when(huggingFaceClient.requestToModel(any(HuggingFaceRequest.class)))
            .thenReturn(response);

        Summarizator summarizator = new Summarizator(summarizationProperties, filteringProperties, huggingFaceClient);
        filter = new Filter(summarizator, filteringProperties);
    }

    @Test
    void checkFiltering() {

        LinkUpdateAvro linkUpdateAvro1 = LinkUpdateAvro.newBuilder()
            .setUserName("mkh_alez")
            .setTitle("title")
            .setTimeOfCreating(OffsetDateTime.now().toString())
            .setDescriptionPreview("spam fake lol")
            .setTypeOfEvent("issue")
            .build();
        LinkUpdateAvro linkUpdateAvro2 = LinkUpdateAvro.newBuilder()
            .setUserName("mkh_alez")
            .setTitle("title")
            .setTimeOfCreating(OffsetDateTime.now().toString())
            .setDescriptionPreview("do something")
            .setTypeOfEvent("issue")
            .build();

        BatchLinkUpdateAvro batchLinkUpdateAvro = BatchLinkUpdateAvro.newBuilder()
            .setId(1)
            .setUrl("github.com/testing/test")
            .setTgChatIds(List.of())
            .setUpdates(new ArrayList<>(List.of(linkUpdateAvro1, linkUpdateAvro2)))
            .build();

        var result = filter.process(batchLinkUpdateAvro);

        assertThat(result.getUpdates().size()).isEqualTo(1);
        assertThat(result.getUpdates().get(0).getDescriptionPreview()).isEqualTo("do something");
    }


}
