package backend.academy.linktracker.bot.repository;

import java.util.List;

public interface IRepository {
    String getResponseFromMessage(String command);
    List<CommandAndDescriptionDTO> getCommandAndDescriptionDTO();
}
