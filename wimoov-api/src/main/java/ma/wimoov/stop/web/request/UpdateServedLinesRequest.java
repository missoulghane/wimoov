package ma.wimoov.stop.web.request;

import java.util.Set;

import jakarta.validation.constraints.NotNull;

public record UpdateServedLinesRequest(@NotNull Set<String> servedLines) {
}
