package ma.wimoov.stop.infrastructure.persistence;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ma.wimoov.shared.infrastructure.audit.AuditableEntity;
import ma.wimoov.stop.domain.valueobject.StopEquipment;

@Entity
@Table(name = "stop")
@Getter
@Setter
@NoArgsConstructor
public class StopEntity extends AuditableEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private double latitude;

    @Column(nullable = false)
    private double longitude;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "stop_served_line", joinColumns = @JoinColumn(name = "stop_id"))
    @Column(name = "line_id", nullable = false)
    private Set<UUID> servedLines = new HashSet<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "stop_equipment", joinColumns = @JoinColumn(name = "stop_id"))
    @Column(name = "equipment", nullable = false)
    @Enumerated(EnumType.STRING)
    private Set<StopEquipment> equipment = new HashSet<>();
}
