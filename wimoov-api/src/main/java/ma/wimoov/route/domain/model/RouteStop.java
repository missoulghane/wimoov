package ma.wimoov.route.domain.model;

import java.util.Objects;

import ma.wimoov.stop.domain.valueobject.StopId;

/**
 * A stop within a route's ordered itinerary. Value object with no identity of its
 * own: its position in Route.stops is its sequence, never persisted as a separate
 * field to avoid drift between an explicit sequence number and actual list order.
 */
public record RouteStop(StopId stopId, Integer timeFromPreviousSeconds, Double distanceFromPreviousMeters) {

    public RouteStop {
        Objects.requireNonNull(stopId, "stopId must not be null");
        if (timeFromPreviousSeconds != null && timeFromPreviousSeconds < 0) {
            throw new IllegalArgumentException("timeFromPreviousSeconds must not be negative");
        }
        if (distanceFromPreviousMeters != null && distanceFromPreviousMeters < 0) {
            throw new IllegalArgumentException("distanceFromPreviousMeters must not be negative");
        }
    }
}
