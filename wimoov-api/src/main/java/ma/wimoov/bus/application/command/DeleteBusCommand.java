package ma.wimoov.bus.application.command;

import ma.wimoov.bus.domain.valueobject.BusId;

public record DeleteBusCommand(BusId id) {
}
