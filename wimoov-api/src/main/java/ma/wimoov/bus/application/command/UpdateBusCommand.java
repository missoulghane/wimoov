package ma.wimoov.bus.application.command;

import ma.wimoov.bus.domain.valueobject.BusId;
import ma.wimoov.bus.domain.valueobject.BusType;

public record UpdateBusCommand(BusId id, String number, BusType type, String description) {
}
