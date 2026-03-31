package backend.academy.linktracker.scrapper.domain.repositories;

import backend.academy.linktracker.scrapper.domain.models.LinkDomain;
import java.util.List;
import java.util.Set;

public interface ChatRepository {
    void registerChat(long chatId);

    void removeChat(long chatId);

    boolean containsChat(long chatId);

    Set<Long> getRegisteredChats();
}
