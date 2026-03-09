package backend.academy.linktracker.scrapper.domain.models;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.List;

@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class ChatDomain {
    @Getter
    @Setter
    private String link;
    @Getter
    @Setter
    @EqualsAndHashCode.Exclude
    private List<String> tags;
}
