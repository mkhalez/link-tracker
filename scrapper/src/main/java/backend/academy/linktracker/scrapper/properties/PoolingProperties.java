package backend.academy.linktracker.scrapper.properties;

import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;

@ConditionalOnProperty(prefix = "app.pooling")
@AllArgsConstructor
@Getter
public class PoolingProperties {
    @Positive
    private int maxPageNumberExternalService;

    @Positive
    private int maxPageNumberLinks;
}
