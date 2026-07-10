package ma.wimoov.bus.domain.valueobject;

import java.util.Objects;
import java.util.UUID;

import ma.wimoov.shared.domain.valueobject.EntityId;

public record BusId(EntityId value) {

    public BusId {
        Objects.requireNonNull(value, "value must not be null");
    }

    public static BusId newId() {
        return new BusId(EntityId.newId());
    }

    public static BusId of(UUID value) {
        return new BusId(EntityId.of(value));
    }

    public static BusId of(String value) {
        return new BusId(EntityId.of(value));
    }

    public UUID asUuid() {
        return value.value();
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
