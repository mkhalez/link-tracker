package backend.academy.linktracker.scrapper.domain.jpa.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "links_chats")
@AllArgsConstructor @Setter @Getter @NoArgsConstructor
public class SubscriberEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "subscriberGenerator")
    @SequenceGenerator(
        name = "subscriberGenerator",
        sequenceName = "links_chats_seq",
        allocationSize = 25
    )
    private Long id;

    @ManyToOne
    @JoinColumn(name = "chat_id")
    private ChatEntity chatEntity;

    @ManyToOne
    @JoinColumn(name = "link_id")
    private LinkEntity linkEntity;
}
