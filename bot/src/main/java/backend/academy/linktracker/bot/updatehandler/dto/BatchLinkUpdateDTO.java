package backend.academy.linktracker.bot.updatehandler.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.List;

@NoArgsConstructor
@Setter
@Getter
public class BatchLinkUpdateDTO {
    private long id;
    private String url;
    private List<Long> tgChatIds;
    private List<LinkUpdateDTO> updates;
}
