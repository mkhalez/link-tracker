package backend.academy.linktracker.bot.updatehandler.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@Setter
@Getter
public class LinkUpdateDTO {
    private String title;
    private String userName;
    private String timeOfCreating;
    private String descriptionPreview;
    private String typeOfEvent;
}
