package backend.academy.linktracker.scrapper.repositories.orm;

import backend.academy.linktracker.scrapper.domain.jpa.entity.LinkEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Set;

public interface JpaLinkRepository extends JpaRepository<LinkEntity, Long> {
    List<LinkEntity> findAllByLinkIn(Set<String> links);

    @Modifying
    @Query("""
        DELETE FROM LinkEntity l
        WHERE l.link = :link
        AND NOT EXISTS(
                SELECT 1 FROM SubscriberEntity s WHERE s.linkEntity.link = l.link
                )
        """)
    void deleteLink(@Param("link") String link);

    @Modifying
    @Query("""
        DELETE FROM LinkEntity l
        WHERE l.link IN :links
        AND NOT EXISTS(
                SELECT 1 FROM SubscriberEntity s WHERE s.linkEntity.link = l.link
                )
        """)
    void deleteLinks(@Param("links") List<String> links);

    LinkEntity getReferenceByLink(String link);

    boolean existsByLink(String link);

    List<LinkEntity> findAllBy(Pageable pageable);
}
