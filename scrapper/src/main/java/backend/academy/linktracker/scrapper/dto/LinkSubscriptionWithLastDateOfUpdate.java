package backend.academy.linktracker.scrapper.dto;

import java.net.URI;
import java.time.OffsetDateTime;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Setter
@Getter
public class LinkSubscriptionWithLastDateOfUpdate {
    private URI link;
    private Long id;
    private OffsetDateTime lastUpdate;
    private List<Long> chatIds;
}
