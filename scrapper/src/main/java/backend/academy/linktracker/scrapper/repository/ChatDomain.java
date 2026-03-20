package backend.academy.linktracker.scrapper.repository;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class ChatDomain {
    @Getter
    @Setter
    @EqualsAndHashCode.Exclude
    private String link;
    @Getter
    @Setter
    private List<String> tags;
}
