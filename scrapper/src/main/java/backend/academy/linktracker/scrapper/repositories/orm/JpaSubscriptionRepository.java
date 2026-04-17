package backend.academy.linktracker.scrapper.repositories.orm;

import backend.academy.linktracker.scrapper.domain.jpa.entity.ChatEntity;
import backend.academy.linktracker.scrapper.domain.jpa.entity.SubscriberEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface JpaSubscriptionRepository extends JpaRepository<SubscriberEntity, Long> {

    @EntityGraph(attributePaths = {"linkEntity", "linkEntity.tagEntities"})
    SubscriberEntity findByChatEntity_ChatIdAndLinkEntity_Link(long chatId, String link);

    boolean existsByChatEntity_ChatIdAndLinkEntity_Link(long chatId, String link);

    @Query("""
            SELECT s.chatEntity
            FROM SubscriberEntity s
            WHERE s.linkEntity.id = :linkId
        """)
    List<ChatEntity> findAllChatsByLinkId(@Param("linkId") long linkId, Pageable pageable);


    @Modifying
    @Query("""
            DELETE FROM SubscriberEntity s
            WHERE s.chatEntity.chatId = :chatId
            AND s.linkEntity.link = :link
        """)
    void removeSubscription(@Param("chatId") long chatId, @Param("link") String link);

    @Query("""
        SELECT DISTINCT s FROM SubscriberEntity s
        JOIN FETCH s.linkEntity l
        LEFT JOIN FETCH l.tagEntities t
        WHERE s.chatEntity.chatId = :chatId
        """)
    List<SubscriberEntity> findAllLinksOfChat(long chatId);

}
