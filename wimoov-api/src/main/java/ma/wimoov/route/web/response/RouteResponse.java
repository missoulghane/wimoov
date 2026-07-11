package ma.wimoov.route.web.response;

import java.util.List;

import ma.wimoov.route.application.dto.RouteView;

public record RouteResponse(String id, String lineId, String direction, String originStopId,
                             String destinationStopId, List<RouteStopResponse> stops) {

    public static RouteResponse from(RouteView view) {
        List<RouteStopResponse> stops = view.stops().stream().map(RouteStopResponse::from).toList();
        return new RouteResponse(view.id().toString(), view.lineId().toString(), view.direction(),
                view.originStopId().toString(), view.destinationStopId().toString(), stops);
    }
}
