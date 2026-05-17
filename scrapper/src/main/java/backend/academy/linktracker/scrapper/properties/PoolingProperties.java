package backend.academy.linktracker.scrapper.properties;

import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "app.pooling")
@AllArgsConstructor
@Getter
@Validated
public class PoolingProperties {
    @Positive
    private int maxPageNumberExternalService;

    @Positive
    private int maxPageNumberLinks;
}
