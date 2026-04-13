package backend.academy.linktracker.scrapper.domain.jpa.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.List;

@Entity
@Table(name = "chats")
@AllArgsConstructor @Setter @Getter @NoArgsConstructor
public class ChatEntity {
    @Id
    private Long chatId;

}
