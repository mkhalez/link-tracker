package backend.academy.linktracker.scrapper.domain.repositories;

public interface ChatRepository {
    void registerChat(long chatId);

    void removeChat(long chatId);

    boolean containsChat(long chatId);
}
