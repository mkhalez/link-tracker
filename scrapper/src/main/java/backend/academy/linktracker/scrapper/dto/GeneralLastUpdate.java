package backend.academy.linktracker.scrapper.dto;

import backend.academy.linktracker.scrapper.clients.dto.LastUpdate;
import java.time.OffsetDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

@Getter
public class GeneralLastUpdate implements LastUpdate {
    @Setter
    private String title;

    @Setter
    @Getter(AccessLevel.NONE)
    private String body;

    private OffsetDateTime creationDate;
    private String type;
    private String userName;

    public GeneralLastUpdate(
            String title, String previewText, OffsetDateTime creationDate, String type, String userName) {
        this.title = title;
        this.body = previewText;
        this.creationDate = creationDate;
        this.type = type;
        this.userName = userName;
    }

    @Override
    public String getPreviewText() {
        return body;
    }
}
