package backend.academy.linktracker.scrapper.clients.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;
import org.jsoup.Jsoup;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@Setter
public class LastUpdateStackOverflow implements LastUpdate{
    private String title;
    private Owner owner;
    @JsonProperty("creation_date")
    private long creationDate;
    private String body;
    private String type;

    protected static int FIRST_DESCRIPTION_INDEX = 0;
    protected static int LAST_DESCRIPTION_INDEX = 197;

    @Override
    public String getType() {
        return type;
    }

    public void setBody(String description) {
        description = Jsoup.parse(description).text();
        if(description.length() <= 200) {
            this.body = description;
        } else {
            this.body = description.substring(FIRST_DESCRIPTION_INDEX, LAST_DESCRIPTION_INDEX) + "...";
        }
    }

    @Setter
    @Getter
    protected static class Owner {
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
    public String getTitle() {
        return title;
    }
}
