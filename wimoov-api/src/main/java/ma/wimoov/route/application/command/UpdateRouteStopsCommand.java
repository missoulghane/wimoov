package ma.wimoov.route.application.command;

import java.util.List;

import ma.wimoov.route.domain.model.RouteStop;
import ma.wimoov.route.domain.valueobject.RouteId;

public record UpdateRouteStopsCommand(RouteId id, List<RouteStop> stops) {
}
