package ma.wimoov.line.domain.valueobject;

import java.util.Objects;
import java.util.UUID;

import ma.wimoov.shared.domain.valueobject.EntityId;

public record LineId(EntityId value) {

    public LineId {
        Objects.requireNonNull(value, "value must not be null");
    }

    public static LineId newId() {
        return new LineId(EntityId.newId());
    }

    public static LineId of(UUID value) {
        return new LineId(EntityId.of(value));
    }

    public static LineId of(String value) {
        return new LineId(EntityId.of(value));
    }

    public UUID asUuid() {
        return value.value();
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
