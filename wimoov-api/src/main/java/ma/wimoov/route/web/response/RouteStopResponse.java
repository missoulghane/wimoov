package ma.wimoov.route.web.response;

import ma.wimoov.route.application.dto.RouteStopView;

public record RouteStopResponse(String stopId, int sequence, Integer timeFromPreviousSeconds,
                                 Double distanceFromPreviousMeters) {

    public static RouteStopResponse from(RouteStopView view) {
        return new RouteStopResponse(view.stopId().toString(), view.sequence(), view.timeFromPreviousSeconds(),
                view.distanceFromPreviousMeters());
    }
}
