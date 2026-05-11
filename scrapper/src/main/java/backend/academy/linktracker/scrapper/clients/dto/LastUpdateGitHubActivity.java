package backend.academy.linktracker.scrapper.clients.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.OffsetDateTime;
import lombok.Getter;
import lombok.Setter;

@Setter
public class LastUpdateGitHubActivity implements LastUpdate {
    private static final int FIRST_DESCRIPTION_INDEX = 0;
    private static final int LAST_DESCRIPTION_INDEX = 197;
    private static final String PULL_REQUEST_TYPE = "pull request";
    private static final String ISSUE_TYPE = "issue";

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

    public void setBody(String description) {
        if (description == null || description.length() <= 200) {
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
