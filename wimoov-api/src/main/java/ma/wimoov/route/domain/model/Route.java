package ma.wimoov.route.domain.model;

import java.util.List;
import java.util.Objects;

import ma.wimoov.line.domain.valueobject.LineId;
import ma.wimoov.route.domain.valueobject.RouteId;
import ma.wimoov.stop.domain.valueobject.StopId;

/**
 * A direction of a bus line (e.g. "Centre ville -> Plage"): an ordered itinerary of
 * stops. Immutable; entity semantics (equals/hashCode by id). Line and stops are
 * referenced by id VO only (rule 2: identity via id VO, never by direct object
 * reference to another aggregate).
 */
public final class Route {

    private static final int MIN_STOPS = 2;

    private final RouteId id;
    private final LineId lineId;
    private final String direction;
    private final StopId originStopId;
    private final StopId destinationStopId;
    private final List<RouteStop> stops;

    private Route(RouteId id, LineId lineId, String direction, StopId originStopId, StopId destinationStopId,
                  List<RouteStop> stops) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.lineId = Objects.requireNonNull(lineId, "lineId must not be null");
        this.direction = requireNonBlank(direction, "direction");
        this.originStopId = Objects.requireNonNull(originStopId, "originStopId must not be null");
        this.destinationStopId = Objects.requireNonNull(destinationStopId, "destinationStopId must not be null");
        this.stops = List.copyOf(Objects.requireNonNull(stops, "stops must not be null"));
        if (this.stops.size() < MIN_STOPS) {
            throw new IllegalArgumentException("a route must have at least " + MIN_STOPS + " stops");
        }
        RouteStop first = this.stops.get(0);
        if (first.timeFromPreviousSeconds() != null || first.distanceFromPreviousMeters() != null) {
            throw new IllegalArgumentException("the first stop must not have a time/distance from a previous stop");
        }
    }

    public static Route create(RouteId id, LineId lineId, String direction, StopId originStopId,
                                StopId destinationStopId, List<RouteStop> stops) {
        return new Route(id, lineId, direction, originStopId, destinationStopId, stops);
    }

    public static Route reconstruct(RouteId id, LineId lineId, String direction, StopId originStopId,
                                     StopId destinationStopId, List<RouteStop> stops) {
        return new Route(id, lineId, direction, originStopId, destinationStopId, stops);
    }

    public Route withDetails(LineId newLineId, String newDirection, StopId newOriginStopId,
                              StopId newDestinationStopId) {
        return new Route(id, newLineId, newDirection, newOriginStopId, newDestinationStopId, stops);
    }

    public Route withStops(List<RouteStop> newStops) {
        return new Route(id, lineId, direction, originStopId, destinationStopId, newStops);
    }

    private static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return value;
    }

    public RouteId getId() {
        return id;
    }

    public LineId getLineId() {
        return lineId;
    }

    public String getDirection() {
        return direction;
    }

    public StopId getOriginStopId() {
        return originStopId;
    }

    public StopId getDestinationStopId() {
        return destinationStopId;
    }

    public List<RouteStop> getStops() {
        return stops;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        return o instanceof Route other && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
