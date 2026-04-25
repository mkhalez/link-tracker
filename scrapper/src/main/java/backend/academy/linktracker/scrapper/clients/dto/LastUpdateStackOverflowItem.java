package backend.academy.linktracker.scrapper.clients.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.OffsetDateTime;

public class LastUpdateStackOverflowItem {
    private OffsetDateTime creationDate;


    public static class User {
        private String displayName;
    }
}
