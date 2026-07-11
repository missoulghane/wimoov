package ma.wimoov.route.web.request;

import jakarta.validation.constraints.NotBlank;

public record UpdateRouteRequest(
        @NotBlank String direction,
        @NotBlank String lineId,
        @NotBlank String originStopId,
        @NotBlank String destinationStopId) {
}
