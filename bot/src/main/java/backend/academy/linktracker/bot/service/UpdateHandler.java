package backend.academy.linktracker.bot.service;

import backend.academy.linktracker.bot.repository.IRepository;
import com.pengrad.telegrambot.Callback;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.BotCommand;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.BaseRequest;
import com.pengrad.telegrambot.request.SendMessage;
import com.pengrad.telegrambot.request.SetMyCommands;
import com.pengrad.telegrambot.response.BaseResponse;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.io.IOException;

@Service
@Slf4j
public class UpdateHandler {
    @Autowired
    private TelegramBot bot;
    @Autowired
    private IRepository repository;

    public void processUpdate(Update update) {
        if (update.message() != null) {
            messageHandler(update.message().chat().id(), update.message().text());
        }
    }

    private void messageHandler(long chatId, String text) {

        SendMessage request = new SendMessage(chatId, repository.getResponseFromMessage(text));

        bot.execute(request, new Callback() {
            @Override
            public void onResponse(BaseRequest request, BaseResponse response) {
                log.atInfo()
                    .addKeyValue("chat_id", chatId)
                    .addKeyValue("request_text", text)
                    .addKeyValue("telegram_ok", response.isOk())
                    .addKeyValue("telegram_description", response.description())
                    .log("telegram request processed successfully");
            }
            @Override
            public void onFailure(BaseRequest request, IOException e) {
                log.atError()
                    .addKeyValue("chat_id", chatId)
                    .addKeyValue("request_text", text)
                    .setCause(e)
                    .log("failed to send message to Telegram");;
            }
        });
    }

    @PostConstruct
    private void init() {
        BotCommand[] botCommands = repository.getCommandAndDescriptionDTO().stream()
            .map(commandAndDescriptionDTO -> new BotCommand(commandAndDescriptionDTO.command(), commandAndDescriptionDTO.description()))
            .toList().toArray(new BotCommand[0]);

        SetMyCommands setMyCommands = new SetMyCommands(botCommands);
        bot.execute(setMyCommands);
    }
}


