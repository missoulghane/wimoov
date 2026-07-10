package ma.wimoov.stop.application.command;

import java.util.Set;

import ma.wimoov.bus.domain.valueobject.BusId;
import ma.wimoov.stop.domain.valueobject.StopEquipment;

public record CreateStopCommand(String name, double latitude, double longitude, Set<BusId> servedLines,
                                 Set<StopEquipment> equipment) {
}
