package ma.wimoov.stop.application.command;

import java.util.Set;

import ma.wimoov.bus.domain.valueobject.BusId;
import ma.wimoov.stop.domain.valueobject.StopId;

public record UpdateServedLinesCommand(StopId id, Set<BusId> servedLines) {
}
