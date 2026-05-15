package backend.academy.linktracker.scrapper.properties;

import jakarta.validation.constraints.NotEmpty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "app.stackoverflow")
@Validated
@Getter
@Setter
@EqualsAndHashCode
@NoArgsConstructor
public class StackoverflowProperties {
    @NotEmpty
    private String key;

    @NotEmpty
    private String site;

    @NotEmpty
    private String url;

    @NotEmpty
    private String nameSiteParameter;

    @NotEmpty
    private String nameKeyParameter;

    @NotEmpty
    private String pageSizeName;

    private int pageSize;

    @NotEmpty
    private String orderName;

    @NotEmpty
    private String order;

    @NotEmpty
    private String sortName;

    @NotEmpty
    private String sort;

    @NotEmpty
    private String answerFilterName;

    @NotEmpty
    private String answerFilter;

    @NotEmpty
    private String commentFilterName;

    @NotEmpty
    private String commentFilter;

    @NotEmpty
    private String titleFilterName;

    @NotEmpty
    private String titleFilter;
}
