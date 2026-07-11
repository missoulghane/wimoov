package ma.wimoov.route.application.command;

import java.util.List;

import ma.wimoov.line.domain.valueobject.LineId;
import ma.wimoov.route.domain.model.RouteStop;
import ma.wimoov.stop.domain.valueobject.StopId;

public record CreateRouteCommand(LineId lineId, String direction, StopId originStopId, StopId destinationStopId,
                                  List<RouteStop> stops) {
}
