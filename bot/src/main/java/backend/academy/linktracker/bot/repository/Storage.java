package backend.academy.linktracker.bot.repository;

import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class Storage {
    private final String START_COMMAND = "/start";
    private final String START_DESCRIPTION = "начать работу с ботом";
    private final String START_RESPONSE = "Добро пожаловать! Используйте /help, чтобы посмотреть доступные команды";

    private final String HELP_COMMAND = "/help";
    private final String HELP_DESCRIPTION = "получать список доступных команд";

    private final String LIST_OF_AVAILABLE_COMMANDS = "список доступных команд:";

    private final Map<String, ResponseAndDescriptionDTO> commands = new HashMap<>();

    public ResponseAndDescriptionDTO getResponse(String command) {
        return commands.get(command);
    }

    @PostConstruct
    private void init() {
        commands.put(START_COMMAND, new ResponseAndDescriptionDTO(START_RESPONSE, START_DESCRIPTION));

        addHelpCommand();
    }

    private void addHelpCommand() {
        List<String> commandsList = commands.keySet().stream().toList();
        StringBuilder stringBuilder = new StringBuilder(LIST_OF_AVAILABLE_COMMANDS);
        for(var command : commandsList) {
            String description = commands.get(command).description();
            stringBuilder.append("\n").append(description).append(": ").append(command);
        }
        stringBuilder.append("\n").append(HELP_DESCRIPTION).append(": ").append(HELP_COMMAND);
        commands.put(HELP_COMMAND, new ResponseAndDescriptionDTO(stringBuilder.toString(), HELP_DESCRIPTION));
    }

    public List<CommandAndDescriptionDTO> getCommandAndDescription() {
        return commands.entrySet().stream()
            .map(entry -> new CommandAndDescriptionDTO(entry.getKey(), entry.getValue().description()))
            .toList();
    }
}
