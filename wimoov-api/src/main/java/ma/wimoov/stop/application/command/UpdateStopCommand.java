package ma.wimoov.stop.application.command;

import java.util.Set;

import ma.wimoov.stop.domain.valueobject.StopEquipment;
import ma.wimoov.stop.domain.valueobject.StopId;

public record UpdateStopCommand(StopId id, String name, double latitude, double longitude,
                                 Set<StopEquipment> equipment) {
}
