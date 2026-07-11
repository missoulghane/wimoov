package ma.wimoov.stop.application.command;

import java.util.Set;

import ma.wimoov.line.domain.valueobject.LineId;
import ma.wimoov.stop.domain.valueobject.StopId;

public record UpdateServedLinesCommand(StopId id, Set<LineId> servedLines) {
}
