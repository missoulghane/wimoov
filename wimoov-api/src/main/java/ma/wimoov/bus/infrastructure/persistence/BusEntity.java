package ma.wimoov.bus.infrastructure.persistence;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ma.wimoov.bus.domain.valueobject.BusStatus;
import ma.wimoov.bus.domain.valueobject.BusType;
import ma.wimoov.shared.infrastructure.audit.AuditableEntity;

@Entity
@Table(name = "bus")
@Getter
@Setter
@NoArgsConstructor
public class BusEntity extends AuditableEntity {

    @Id
    private UUID id;

    @Column(nullable = false, unique = true)
    private String number;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BusType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BusStatus status;

    @Column
    private String description;
}
