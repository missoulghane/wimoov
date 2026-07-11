package ma.wimoov.line.infrastructure.persistence;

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
import ma.wimoov.line.domain.valueobject.LineStatus;
import ma.wimoov.line.domain.valueobject.LineType;
import ma.wimoov.shared.infrastructure.audit.AuditableEntity;

@Entity
@Table(name = "line")
@Getter
@Setter
@NoArgsConstructor
public class LineEntity extends AuditableEntity {

    @Id
    private UUID id;

    @Column(nullable = false, unique = true)
    private String number;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private LineType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private LineStatus status;

    @Column
    private String description;
}
