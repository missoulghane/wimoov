package ma.wimoov.stop.domain.valueobject;

import java.util.Objects;
import java.util.UUID;

import ma.wimoov.shared.domain.valueobject.EntityId;

public record StopId(EntityId value) {

    public StopId {
        Objects.requireNonNull(value, "value must not be null");
    }

    public static StopId newId() {
        return new StopId(EntityId.newId());
    }

    public static StopId of(UUID value) {
        return new StopId(EntityId.of(value));
    }

    public static StopId of(String value) {
        return new StopId(EntityId.of(value));
    }

    public UUID asUuid() {
        return value.value();
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
