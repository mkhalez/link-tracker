package backend.academy.linktracker.ai;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;

import backend.academy.linktracker.ai.clients.HuggingFaceClient;
import backend.academy.linktracker.ai.clients.dto.ChoiceResponse;
import backend.academy.linktracker.ai.clients.dto.HuggingFaceRequest;
import backend.academy.linktracker.ai.clients.dto.HuggingFaceResponse;
import backend.academy.linktracker.ai.clients.dto.MessageResponse;
import backend.academy.linktracker.ai.properties.FilteringProperties;
import backend.academy.linktracker.ai.properties.SummarizationProperties;
import backend.academy.linktracker.ai.services.implementation.Filter;
import backend.academy.linktracker.ai.services.implementation.Summarizator;
import backend.academy.linktracker.infrastructure.avro.BatchLinkUpdateAvro;
import backend.academy.linktracker.infrastructure.avro.LinkUpdateAvro;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class AiAgentTest {
    @Mock
    HuggingFaceClient huggingFaceClient;

    Filter filter;

    @BeforeEach
    void setUpDeterministicAiResponse() {
        FilteringProperties filteringProperties =
                new FilteringProperties(Set.of("spam", "ads", "promo"), Set.of("bot-user"), 5);

        SummarizationProperties summarizationProperties =
                new SummarizationProperties(10, "test.com", "test-token", "prompt", "model", 2000);

        var response = new HuggingFaceResponse(
                "1",
                new ArrayList<>(
                        List.of(new ChoiceResponse(new MessageResponse("short content", "reasoning", "mega brain")))),
                OffsetDateTime.now(),
                "model");

        Mockito.lenient()
                .when(huggingFaceClient.requestToModel(any(HuggingFaceRequest.class)))
                .thenReturn(response);

        Summarizator summarizator = new Summarizator(summarizationProperties, filteringProperties, huggingFaceClient);
        filter = new Filter(summarizator, filteringProperties);
    }

    @Test
    void checkFilteringStopWords() {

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

    @Test
    void checkFilteringAuthors() {

        LinkUpdateAvro linkUpdateAvro1 = LinkUpdateAvro.newBuilder()
                .setUserName("test-bot")
                .setTitle("title")
                .setTimeOfCreating(OffsetDateTime.now().toString())
                .setDescriptionPreview("test")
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

    @Test
    void checkFilteringByMinLength() {

        LinkUpdateAvro linkUpdateAvro1 = LinkUpdateAvro.newBuilder()
                .setUserName("test-bot")
                .setTitle("title")
                .setTimeOfCreating(OffsetDateTime.now().toString())
                .setDescriptionPreview("1")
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

    @Test
    void checkSummarizationAction() {

        LinkUpdateAvro linkUpdateAvro = LinkUpdateAvro.newBuilder()
                .setUserName("mkh_alez")
                .setTitle("title")
                .setTimeOfCreating(OffsetDateTime.now().toString())
                .setDescriptionPreview(
                        "Утренний свет медленно заливает комнату, принося с собой ощущение нового начала. Чашка горячего кофе помогает окончательно проснуться, а мысли постепенно упорядочиваются. Впереди целый день, полный возможностей, задач и встреч. Важно ценить эти спокойные минуты, ведь они дают энергию для свершений. Жизнь состоит из таких мгновений, создающих уникальную картину нашего личного времени.")
                .setTypeOfEvent("issue")
                .build();

        BatchLinkUpdateAvro batchLinkUpdateAvro = BatchLinkUpdateAvro.newBuilder()
                .setId(1)
                .setUrl("github.com/testing/test")
                .setTgChatIds(List.of())
                .setUpdates(new ArrayList<>(List.of(linkUpdateAvro)))
                .build();

        var result = filter.process(batchLinkUpdateAvro);

        assertThat(result.getUpdates().size()).isEqualTo(1);
        assertThat(result.getUpdates().get(0).getDescriptionPreview()).isEqualTo("short content");
        Mockito.verify(huggingFaceClient, Mockito.times(1)).requestToModel(any(HuggingFaceRequest.class));
    }

    @Test
    void checkNotSummarizationAction() {

        LinkUpdateAvro linkUpdateAvro = LinkUpdateAvro.newBuilder()
                .setUserName("mkh_alez")
                .setTitle("title")
                .setTimeOfCreating(OffsetDateTime.now().toString())
                .setDescriptionPreview("without summarization")
                .setTypeOfEvent("issue")
                .build();

        BatchLinkUpdateAvro batchLinkUpdateAvro = BatchLinkUpdateAvro.newBuilder()
                .setId(1)
                .setUrl("github.com/testing/test")
                .setTgChatIds(List.of())
                .setUpdates(new ArrayList<>(List.of(linkUpdateAvro)))
                .build();

        var result = filter.process(batchLinkUpdateAvro);

        assertThat(result.getUpdates().size()).isEqualTo(1);
        assertThat(result.getUpdates().get(0).getDescriptionPreview()).isEqualTo("without summarization");
        Mockito.verify(huggingFaceClient, Mockito.times(0)).requestToModel(any(HuggingFaceRequest.class));
    }
}
