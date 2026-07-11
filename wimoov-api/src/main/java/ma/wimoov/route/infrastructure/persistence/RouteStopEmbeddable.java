package ma.wimoov.route.infrastructure.persistence;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RouteStopEmbeddable {

    @Column(name = "stop_id", nullable = false)
    private UUID stopId;

    @Column(name = "time_from_previous_seconds")
    private Integer timeFromPreviousSeconds;

    @Column(name = "distance_from_previous_meters")
    private Double distanceFromPreviousMeters;
}
