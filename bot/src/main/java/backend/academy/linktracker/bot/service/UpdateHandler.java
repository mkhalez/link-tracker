package backend.academy.linktracker.bot.service;

import backend.academy.linktracker.bot.repository.IRepository;
import com.pengrad.telegrambot.Callback;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.BaseRequest;
import com.pengrad.telegrambot.request.SendMessage;
import com.pengrad.telegrambot.response.BaseResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.io.IOException;

@Service
public class UpdateHandler {
    @Autowired
    private TelegramBot bot;
    @Autowired
    private IRepository repository;

    public void processUpdate(Update update) {
        if (update.message() != null) {
            messageHandler(update);
        }
    }

    private void messageHandler(Update update) {
        long chatId = update.message().chat().id();
        String text = update.message().text();
        SendMessage request = new SendMessage(chatId, repository.getResponseFromMessage(text));

        bot.execute(request, new Callback() {
            @Override
            public void onResponse(BaseRequest request, BaseResponse response) {

            }
            @Override
            public void onFailure(BaseRequest request, IOException e) {

            }
        });
    }
}


