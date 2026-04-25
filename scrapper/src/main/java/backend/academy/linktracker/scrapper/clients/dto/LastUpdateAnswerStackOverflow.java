package backend.academy.linktracker.scrapper.clients.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@Setter
public class LastUpdateAnswerStackOverflow implements LastUpdate {
    private String title;
    private Owner owner;
    @JsonProperty("creation_date")
    private long creationDate;
    private String body;
    private static final String TYPE = "answer";

    private static int FIRST_DESCRIPTION_INDEX = 0;
    private static int LAST_DESCRIPTION_INDEX = 197;

    public void setBody(String description) {
        if(description.length() <= 200) {
            this.body = description;
        } else {
            this.body = description.substring(FIRST_DESCRIPTION_INDEX, LAST_DESCRIPTION_INDEX) + "...";
        }
    }

    @Setter
    @Getter
    private static class Owner {
        @JsonProperty("display_name")
        private String displayName;
    }

    @Override
    public String getUserName() {
        return owner.displayName;
    }

    @Override
    public OffsetDateTime getCreationDate() {
        return Instant.ofEpochSecond(creationDate).atOffset(ZoneOffset.UTC);
    }

    @Override
    public String getPreviewText() {
        return body;
    }

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public String getTitle() {
        return title;
    }
}
