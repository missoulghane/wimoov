package ma.wimoov.bus.application.command;

import ma.wimoov.bus.domain.valueobject.BusType;

public record CreateBusCommand(String number, BusType type, String description) {
}
