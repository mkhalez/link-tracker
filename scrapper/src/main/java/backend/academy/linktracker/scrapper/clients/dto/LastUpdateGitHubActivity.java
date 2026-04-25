package backend.academy.linktracker.scrapper.clients.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import java.time.OffsetDateTime;

@Setter
public class LastUpdateGitHubActivity implements LastUpdate {
    private final static int FIRST_DESCRIPTION_INDEX = 0;
    private final static int LAST_DESCRIPTION_INDEX = 197;
    private final static String PULL_REQUEST_TYPE = "pull request";
    private final static String ISSUE_TYPE = "issue";

    private String title;
    @JsonProperty("created_at")
    private OffsetDateTime dateOfCreate;
    private String body;
    private User user;
    @JsonProperty("pull_request")
    private Object pullRequest;

    @Override
    public String getType() {
        return pullRequest == null ? ISSUE_TYPE : PULL_REQUEST_TYPE;
    }


    public void setDescription(String description) {
        if(description.length() <= 200) {
            this.body = description;
        } else {
            this.body = description.substring(FIRST_DESCRIPTION_INDEX, LAST_DESCRIPTION_INDEX) + "...";
        }
    }

    @Override
    public String getTitle() {
        return title;
    }

    @Override
    public String getUserName() {
        return user.getLogin();
    }

    @Override
    public OffsetDateTime getCreationDate() {
        return dateOfCreate;
    }

    @Override
    public String getPreviewText() {
        return body;
    }

    @Setter
    @Getter
    private static class User {
        private String login;
    }
}
