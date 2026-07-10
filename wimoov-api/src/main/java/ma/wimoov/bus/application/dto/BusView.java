package ma.wimoov.bus.application.dto;

import ma.wimoov.bus.domain.model.Bus;
import ma.wimoov.bus.domain.valueobject.BusId;
import ma.wimoov.bus.domain.valueobject.BusStatus;
import ma.wimoov.bus.domain.valueobject.BusType;

public record BusView(BusId id, String number, BusType type, BusStatus status, String description) {

    public static BusView from(Bus bus) {
        return new BusView(bus.getId(), bus.getNumber(), bus.getType(), bus.getStatus(), bus.getDescription());
    }
}
