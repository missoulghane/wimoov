package ma.wimoov.bus.web.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import ma.wimoov.bus.domain.valueobject.BusType;

public record CreateBusRequest(@NotBlank String number, @NotNull BusType type, String description) {
}
