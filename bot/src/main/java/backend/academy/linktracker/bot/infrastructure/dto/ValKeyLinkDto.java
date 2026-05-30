package backend.academy.linktracker.bot.infrastructure.dto;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ValKeyLinkDto {
    private String link;

    private List<String> tags;
}
