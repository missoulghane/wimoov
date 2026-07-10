package ma.wimoov.bus.domain.model;

import java.util.Objects;

import ma.wimoov.bus.domain.valueobject.BusId;
import ma.wimoov.bus.domain.valueobject.BusStatus;
import ma.wimoov.bus.domain.valueobject.BusType;

/**
 * Bus line reference aggregate. Immutable; entity semantics (equals/hashCode by id).
 */
public final class Bus {

    private final BusId id;
    private final String number;
    private final BusType type;
    private final BusStatus status;
    private final String description;

    private Bus(BusId id, String number, BusType type, BusStatus status, String description) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.number = requireNonBlank(number, "number");
        this.type = Objects.requireNonNull(type, "type must not be null");
        this.status = Objects.requireNonNull(status, "status must not be null");
        this.description = description;
    }

    public static Bus create(BusId id, String number, BusType type, String description) {
        return new Bus(id, number, type, BusStatus.ACTIVE, description);
    }

    public static Bus reconstruct(BusId id, String number, BusType type, BusStatus status, String description) {
        return new Bus(id, number, type, status, description);
    }

    public Bus withDetails(String newNumber, BusType newType, String newDescription) {
        return new Bus(id, newNumber, newType, status, newDescription);
    }

    public Bus withStatus(BusStatus newStatus) {
        return new Bus(id, number, type, newStatus, description);
    }

    private static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return value;
    }

    public BusId getId() {
        return id;
    }

    public String getNumber() {
        return number;
    }

    public BusType getType() {
        return type;
    }

    public BusStatus getStatus() {
        return status;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        return o instanceof Bus other && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
