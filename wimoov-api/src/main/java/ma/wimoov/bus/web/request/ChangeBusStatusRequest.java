package ma.wimoov.bus.web.request;

import jakarta.validation.constraints.NotNull;
import ma.wimoov.bus.domain.valueobject.BusStatus;

public record ChangeBusStatusRequest(@NotNull BusStatus status) {
}
