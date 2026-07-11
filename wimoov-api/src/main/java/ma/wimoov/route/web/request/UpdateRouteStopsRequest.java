package ma.wimoov.route.web.request;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

public record UpdateRouteStopsRequest(@NotEmpty @Valid List<RouteStopItemRequest> stops) {
}
