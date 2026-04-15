package backend.academy.linktracker.scrapper.repositories.orm;

import backend.academy.linktracker.scrapper.domain.jpa.entity.ChatEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JpaChatRepository extends JpaRepository<ChatEntity, Long> {
    @Modifying
    @Query("""
        DELETE FROM ChatEntity c
        WHERE c.chatId = :chatId
        """)
    void deleteById(@Param("chatId") long chatId);
}
