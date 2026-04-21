package backend.academy.linktracker.scrapper.repositories.orm;

import backend.academy.linktracker.scrapper.domain.jpa.entity.TagEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JpaTagRepository extends JpaRepository<TagEntity, Long> {
    @Modifying
    @Query("""
        DELETE FROM TagEntity t
        WHERE t.chatEntity.chatId = :chatId
        AND t.linkEntity.link = :link
        """)
    void removeTagsOfChatLink(@Param("link") String link, @Param("chatId") long chatId);

    @Modifying
    @Query("""
            DELETE FROM TagEntity t
            WHERE t.chatEntity.chatId = :chatId
            AND t.linkEntity.link = :link
            AND t.tag IN (:tags)
            """)
    void removeTagsOfChatLink(
            @Param("chatId") long chatId, @Param("link") String link, @Param("tags") List<String> tags);
}
