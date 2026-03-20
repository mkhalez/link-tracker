package backend.academy.linktracker.scrapper.handlers.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "app.error.scrapper-controller")
@Validated
@Getter
@Setter
public class ScrapperErrorProperties {
    @NotEmpty
    private String massageIsLessThanOne;
    @NotEmpty
    private String descriptionIncorrectResponseParameter;
    @NotEmpty
    private String massageIdExist;
    @NotEmpty
    private String descriptionIdExist;
    @NotEmpty
    private String massageSuccess;
}
