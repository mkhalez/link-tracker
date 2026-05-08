package backend.academy.linktracker.scrapper.services;

public interface ChatService {
    void registerChat(long chatId);

    void removeChat(long chatID);
}
