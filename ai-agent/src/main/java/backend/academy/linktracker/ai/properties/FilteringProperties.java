package backend.academy.linktracker.ai.properties;

import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;
import java.util.Set;

@ConfigurationProperties(prefix = "ai-agent.filtering")
@AllArgsConstructor
@Getter
@Validated
public class FilteringProperties {
    private Set<String> stopWords;

    private Set<String> excludedAuthors;

    @Positive
    private int minLength;
}
