package ma.wimoov.line.web.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import ma.wimoov.line.domain.valueobject.LineType;

public record UpdateLineRequest(@NotBlank String number, @NotNull LineType type, String description) {
}
