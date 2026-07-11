package ma.wimoov.route.infrastructure.persistence;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ma.wimoov.shared.infrastructure.audit.AuditableEntity;

@Entity
@Table(name = "route")
@Getter
@Setter
@NoArgsConstructor
public class RouteEntity extends AuditableEntity {

    @Id
    private UUID id;

    @Column(name = "line_id", nullable = false)
    private UUID lineId;

    @Column(nullable = false)
    private String direction;

    @Column(name = "origin_stop_id", nullable = false)
    private UUID originStopId;

    @Column(name = "destination_stop_id", nullable = false)
    private UUID destinationStopId;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "route_stop", joinColumns = @JoinColumn(name = "route_id"))
    @OrderColumn(name = "sequence")
    private List<RouteStopEmbeddable> stops = new ArrayList<>();
}
