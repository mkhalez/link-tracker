package backend.academy.linktracker.scrapper.domain.jpa.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.OffsetDateTime;
import java.util.List;

@Entity
@Table(name = "links")
@AllArgsConstructor @Setter @Getter @NoArgsConstructor
public class LinkEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "linkGenerator")
    @SequenceGenerator(
        name = "linkGenerator",
        sequenceName = "links_seq",
        allocationSize = 25
    )
    private Long id;

    private String link;

    @Column(name = "updated_date_time")
    private OffsetDateTime updatedDateTime;

    @OneToMany(mappedBy = "linkEntity")
    private List<TagEntity> tagEntities;
}
