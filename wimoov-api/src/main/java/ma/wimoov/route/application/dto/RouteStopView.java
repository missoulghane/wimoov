package ma.wimoov.route.application.dto;

import ma.wimoov.route.domain.model.RouteStop;
import ma.wimoov.stop.domain.valueobject.StopId;

public record RouteStopView(StopId stopId, int sequence, Integer timeFromPreviousSeconds,
                             Double distanceFromPreviousMeters) {

    public static RouteStopView from(RouteStop routeStop, int sequence) {
        return new RouteStopView(routeStop.stopId(), sequence, routeStop.timeFromPreviousSeconds(),
                routeStop.distanceFromPreviousMeters());
    }
}
