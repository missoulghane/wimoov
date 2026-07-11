package ma.wimoov.route.application.command;

import ma.wimoov.line.domain.valueobject.LineId;
import ma.wimoov.route.domain.valueobject.RouteId;
import ma.wimoov.stop.domain.valueobject.StopId;

public record UpdateRouteCommand(RouteId id, LineId lineId, String direction, StopId originStopId,
                                  StopId destinationStopId) {
}
