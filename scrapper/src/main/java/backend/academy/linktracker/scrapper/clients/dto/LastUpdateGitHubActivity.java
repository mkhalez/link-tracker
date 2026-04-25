package backend.academy.linktracker.scrapper.clients.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import java.time.OffsetDateTime;

@Getter
@Setter
public class LastUpdateGitHubActivity {
    private static int FIRST_DESCRIPTION_INDEX = 0;
    private static int LAST_DESCRIPTION_INDEX = 197;

    private String title;
    @JsonProperty("created_at")
    private OffsetDateTime dateOfCreate;
    private String body;
    private User user;
    @JsonProperty("pull_request")
    private Object pullRequest;

    public boolean isPullRequest() {
        return pullRequest != null;
    }

    public void setDescription(String description) {
        if(description.length() <= 200) {
            this.body = description;
        } else {
            this.body = description.substring(FIRST_DESCRIPTION_INDEX, LAST_DESCRIPTION_INDEX) + "...";
        }
    }

    @Setter
    @Getter
    public static class User {
        private String login;
    }
}
