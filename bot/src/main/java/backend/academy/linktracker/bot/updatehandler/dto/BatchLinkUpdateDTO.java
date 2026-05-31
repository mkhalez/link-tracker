package backend.academy.linktracker.bot.updatehandler.dto;

import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@Setter
@Getter
public class BatchLinkUpdateDTO {
    private long id;
    private String url;
    private List<Long> tgChatIds;
    private List<LinkUpdateDTO> updates;
}
