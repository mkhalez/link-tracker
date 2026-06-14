package backend.academy.linktracker.ai.properties;

import jakarta.annotation.PostConstruct;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "ai-agent.summarization")
@Getter
@Validated
@AllArgsConstructor
public class SummarizationProperties {
    @Positive
    private int threshold;

    @NotEmpty
    private String url;

    @NotEmpty
    private String token;

    @NotEmpty
    private String prompt;

    @NotEmpty
    private String model;

    @Positive
    private int restClientConnectionRequestTimeout;
}
