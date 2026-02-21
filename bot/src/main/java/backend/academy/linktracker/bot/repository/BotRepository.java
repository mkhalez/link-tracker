package backend.academy.linktracker.bot.repository;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

@Repository
public class BotRepository implements IRepository {
    private final String ERROR = "Неизвестная команда. Воспользуйтесь /help, чтобы посмотреть список доступных команд";
    @Autowired
    private Storage storage;

    @Override
    public String getResponseFromMessage(String command) {
        ResponseAndDescriptionDTO responseAndDescriptionDTO = storage.getResponse(command);

        if(responseAndDescriptionDTO == null) {
            return ERROR;
        }

        return responseAndDescriptionDTO.response();
    }
}
