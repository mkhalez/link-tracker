package backend.academy.linktracker.ai.services.implementation;

import backend.academy.linktracker.ai.clients.HuggingFaceClient;
import backend.academy.linktracker.ai.clients.dto.HuggingFaceRequest;
import backend.academy.linktracker.ai.clients.dto.HuggingFaceResponse;
import backend.academy.linktracker.ai.clients.dto.MessageRequest;
import backend.academy.linktracker.ai.properties.FilteringProperties;
import backend.academy.linktracker.ai.properties.SummarizationProperties;
import backend.academy.linktracker.ai.services.MessageProcessor;
import backend.academy.linktracker.infrastructure.avro.BatchLinkUpdateAvro;
import jakarta.annotation.PostConstruct;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class Summarizator implements MessageProcessor {
    private final SummarizationProperties summarizationProperties;
    private final FilteringProperties filteringProperties;
    private final HuggingFaceClient huggingFaceClient;
    private String prompt;
    private static final String STOP_WORDS_DESCRIPTION = "Суммаризированный текст не должен включать слова: ";
    private static final String CURRENT_TEXT = "Текст для суммаризации: ";
    private static final String ROLE = "user";
    private static final int FIRST_CHOICE = 0;

    @PostConstruct
    private void addStopWords() {
        StringBuilder builder = new StringBuilder(summarizationProperties.getPrompt());
        builder.append(STOP_WORDS_DESCRIPTION);
        filteringProperties.getStopWords().forEach(word -> builder.append(word).append(" "));
        prompt = builder + CURRENT_TEXT;
    }

    @Override
    @Retryable(
            retryFor = Exception.class,
            maxAttemptsExpression = "${ai-agent.summarization.max-attempts}",
            backoff =
                    @Backoff(
                            delayExpression = "${ai-agent.summarization.delay}",
                            multiplierExpression = "${ai-agent.summarization.multiplier}"))
    public BatchLinkUpdateAvro process(BatchLinkUpdateAvro batchLinkUpdateAvro) {
        for (var update : batchLinkUpdateAvro.getUpdates()) {
            if (checkCurrentNUmberOfWords(update.getDescriptionPreview())) {

                HuggingFaceResponse response = huggingFaceClient.requestToModel(new HuggingFaceRequest(
                        List.of(new MessageRequest(ROLE, prompt + update.getDescriptionPreview())),
                        summarizationProperties.getModel()));

                update.setDescriptionPreview(
                        response.choices().get(FIRST_CHOICE).message().content());
            }
        }

        log.atInfo()
                .addKeyValue("event", "summarization")
                .addKeyValue("batch link update id", batchLinkUpdateAvro.getId())
                .log();

        return batchLinkUpdateAvro;
    }

    private boolean checkCurrentNUmberOfWords(String text) {
        return text.split("[^\\p{L}\\p{N}]+").length > summarizationProperties.getThreshold();
    }
}
