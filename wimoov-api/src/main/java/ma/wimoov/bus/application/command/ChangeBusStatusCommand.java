package ma.wimoov.bus.application.command;

import ma.wimoov.bus.domain.valueobject.BusId;
import ma.wimoov.bus.domain.valueobject.BusStatus;

public record ChangeBusStatusCommand(BusId id, BusStatus status) {
}
