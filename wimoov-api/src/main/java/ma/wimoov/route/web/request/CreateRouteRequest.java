package ma.wimoov.route.web.request;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

public record CreateRouteRequest(
        @NotBlank String lineId,
        @NotBlank String direction,
        @NotBlank String originStopId,
        @NotBlank String destinationStopId,
        @NotEmpty @Valid List<RouteStopItemRequest> stops) {
}
