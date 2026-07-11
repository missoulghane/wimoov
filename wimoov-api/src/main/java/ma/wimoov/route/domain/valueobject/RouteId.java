package ma.wimoov.route.domain.valueobject;

import java.util.Objects;
import java.util.UUID;

import ma.wimoov.shared.domain.valueobject.EntityId;

public record RouteId(EntityId value) {

    public RouteId {
        Objects.requireNonNull(value, "value must not be null");
    }

    public static RouteId newId() {
        return new RouteId(EntityId.newId());
    }

    public static RouteId of(UUID value) {
        return new RouteId(EntityId.of(value));
    }

    public static RouteId of(String value) {
        return new RouteId(EntityId.of(value));
    }

    public UUID asUuid() {
        return value.value();
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
