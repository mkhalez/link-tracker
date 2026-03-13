package backend.academy.linktracker.scrapper.domain.models;

import java.time.OffsetDateTime;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Setter
@Getter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class LinkDomain {
    private String link;
    private List<String> tags;
    private OffsetDateTime dateTime;

    @EqualsAndHashCode.Include
    private long id;
}
