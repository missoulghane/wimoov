package ma.wimoov.route.web.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record RouteStopItemRequest(
        @NotBlank String stopId,
        @Min(0) Integer timeFromPreviousSeconds,
        @DecimalMin(value = "0", inclusive = true) Double distanceFromPreviousMeters) {
}
