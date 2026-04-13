package backend.academy.linktracker.scrapper.repositories.orm;

import backend.academy.linktracker.scrapper.domain.jpa.entity.ChatEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaChatRepository extends JpaRepository<ChatEntity, Long> {}
