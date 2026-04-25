package backend.academy.linktracker.scrapper.properties;

import jakarta.validation.constraints.NotEmpty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "app.github")
@Validated
@Getter
@Setter
@EqualsAndHashCode
@NoArgsConstructor
public class GithubProperties {
    @NotEmpty
    private String token;

    @NotEmpty
    private String acceptName;

    @NotEmpty
    private String acceptValue;

    @NotEmpty
    private String authorizationName;

    @NotEmpty
    private String authorizationValue;

    @NotEmpty
    private String githubApiName;

    @NotEmpty
    private String githubApiValue;

    @NotEmpty
    private String baseUrl;

    @NotEmpty
    private String perPageName;

    private int perPage;

    @NotEmpty
    private String sortName;

    @NotEmpty
    private String sort;

    @NotEmpty
    private String directionName;

    @NotEmpty
    private String direction;

}
