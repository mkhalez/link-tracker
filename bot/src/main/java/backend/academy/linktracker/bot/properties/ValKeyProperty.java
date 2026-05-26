package backend.academy.linktracker.bot.properties;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;
import java.util.List;

@ConfigurationProperties(prefix = "valkey")
@Validated
@Setter
@Getter
public class ValKeyProperty {
    @NotEmpty
    private String cacheName;

    @Positive
    private int ttl;

    private List<@Positive  Integer> ports;

    @NotEmpty
    private String hostName;

    @Positive
    private int maxRedirects;

    @Positive
    private int timeout;
}
