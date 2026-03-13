package backend.academy.linktracker.scrapper.properties;

import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "app.error.scrapper-controller")
@Validated
@Getter
@Setter
public class ScrapperProperties {
    @NotEmpty
    private String incorrectResponseParameter;

    @NotEmpty
    private String chatExist;

    @NotEmpty
    private String chatSuccessRegistered;

    @NotEmpty
    private String linkSuccessAdding;

    @NotEmpty
    private String incorrectAddLinkResponseParameter;

    @NotEmpty
    private String chatNotExist;

    @NotEmpty
    private String linkBeingTrack;
}
