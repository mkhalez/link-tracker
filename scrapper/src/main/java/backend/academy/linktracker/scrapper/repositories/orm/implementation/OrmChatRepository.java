package backend.academy.linktracker.scrapper.repositories.orm.implementation;

import backend.academy.linktracker.scrapper.domain.jpa.entity.ChatEntity;
import backend.academy.linktracker.scrapper.domain.repositories.ChatRepository;
import backend.academy.linktracker.scrapper.repositories.orm.JpaChatRepository;
import lombok.AllArgsConstructor;
import java.util.ArrayList;

@AllArgsConstructor
public class OrmChatRepository implements ChatRepository {
    private final JpaChatRepository jpaChatRepository;

    @Override
    public void registerChat(long chatId) {
        ChatEntity chat = new ChatEntity(chatId, new ArrayList<>(), new ArrayList<>());
        jpaChatRepository.save(chat);
    }

    @Override
    public void removeChat(long chatId) {
        jpaChatRepository.deleteById(chatId);
    }

    @Override
    public boolean containsChat(long chatId) {
        return jpaChatRepository.existsById(chatId);
    }
}
