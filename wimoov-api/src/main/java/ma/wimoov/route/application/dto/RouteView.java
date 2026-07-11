package ma.wimoov.route.application.dto;

import java.util.List;
import java.util.stream.IntStream;

import ma.wimoov.line.domain.valueobject.LineId;
import ma.wimoov.route.domain.model.Route;
import ma.wimoov.route.domain.valueobject.RouteId;
import ma.wimoov.stop.domain.valueobject.StopId;

public record RouteView(RouteId id, LineId lineId, String direction, StopId originStopId, StopId destinationStopId,
                         List<RouteStopView> stops) {

    public static RouteView from(Route route) {
        List<RouteStopView> stops = IntStream.range(0, route.getStops().size())
                .mapToObj(index -> RouteStopView.from(route.getStops().get(index), index + 1))
                .toList();
        return new RouteView(route.getId(), route.getLineId(), route.getDirection(), route.getOriginStopId(),
                route.getDestinationStopId(), stops);
    }
}
