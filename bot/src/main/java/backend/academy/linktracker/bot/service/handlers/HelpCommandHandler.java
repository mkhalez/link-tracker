package backend.academy.linktracker.bot.service.handlers;

import backend.academy.linktracker.bot.service.handlers.interfaces.CommandHandler;
import backend.academy.linktracker.bot.service.handlers.interfaces.CommandMeta;
import com.pengrad.telegrambot.Callback;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.BaseRequest;
import com.pengrad.telegrambot.request.SendMessage;
import com.pengrad.telegrambot.response.BaseResponse;
import jakarta.annotation.PostConstruct;
import jakarta.validation.constraints.NotEmpty;
import java.io.IOException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Slf4j
@RequiredArgsConstructor
@Validated
@ConfigurationProperties(prefix = "app.handlers.help")
public class HelpCommandHandler implements CommandHandler {
    @NotEmpty
    private final String name;

    @NotEmpty
    private final String description;

    @NotEmpty
    private final String responseFromFile;

    @Autowired
    private TelegramBot bot;

    private String response;

    @Autowired
    private List<CommandMeta> commandMetasList;

    @Override
    public void handle(Update update) {
        long chatId = update.message().chat().id();
        String requestText = update.message().text();
        SendMessage request = new SendMessage(chatId, response);

        bot.execute(request, new Callback() {
            @Override
            public void onResponse(BaseRequest request, BaseResponse response) {
                log.atInfo()
                        .addKeyValue("chat_id", chatId)
                        .addKeyValue("request_text", requestText)
                        .addKeyValue("telegram_ok", response.isOk())
                        .addKeyValue("telegram_description", response.description())
                        .log("telegram request processed successfully");
            }

            @Override
            public void onFailure(BaseRequest request, IOException e) {
                log.atError()
                        .addKeyValue("chat_id", chatId)
                        .addKeyValue("request_text", requestText)
                        .setCause(e)
                        .log("failed to send message to Telegram");
                ;
            }
        });
    }

    @Override
    public String getCommand() {
        return name;
    }

    @Override
    public String getDescription() {
        return description;
    }

    @PostConstruct
    void createListOfCommands() {
        StringBuilder stringBuilder = new StringBuilder(responseFromFile);
        stringBuilder.append(":\n");

        for (var commandMeta : commandMetasList) {
            stringBuilder
                    .append(commandMeta.getDescription())
                    .append(": ")
                    .append(commandMeta.getCommand())
                    .append("\n");
        }

        stringBuilder.append(description).append(": ").append(name);

        response = stringBuilder.toString();
    }
}
