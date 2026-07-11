package ma.wimoov.stop.application.command;

import java.util.Set;

import ma.wimoov.line.domain.valueobject.LineId;
import ma.wimoov.stop.domain.valueobject.StopEquipment;

public record CreateStopCommand(String name, double latitude, double longitude, Set<LineId> servedLines,
                                 Set<StopEquipment> equipment) {
}
