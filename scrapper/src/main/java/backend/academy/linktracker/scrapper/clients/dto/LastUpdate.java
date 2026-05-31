package backend.academy.linktracker.scrapper.clients.dto;

import java.time.OffsetDateTime;

public interface LastUpdate {
    String getTitle();

    String getUserName();

    OffsetDateTime getCreationDate();

    String getPreviewText();

    String getType();

    void setTitle(String title);

    void setBody(String body);
}
