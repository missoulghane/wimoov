package ma.wimoov.line.web.request;

import jakarta.validation.constraints.NotNull;
import ma.wimoov.line.domain.valueobject.LineStatus;

public record ChangeLineStatusRequest(@NotNull LineStatus status) {
}
