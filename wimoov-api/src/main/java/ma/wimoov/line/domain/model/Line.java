package ma.wimoov.line.domain.model;

import java.util.Objects;

import ma.wimoov.line.domain.valueobject.LineId;
import ma.wimoov.line.domain.valueobject.LineStatus;
import ma.wimoov.line.domain.valueobject.LineType;

/**
 * Bus line reference aggregate. Immutable; entity semantics (equals/hashCode by id).
 */
public final class Line {

    private final LineId id;
    private final String number;
    private final LineType type;
    private final LineStatus status;
    private final String description;

    private Line(LineId id, String number, LineType type, LineStatus status, String description) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.number = requireNonBlank(number, "number");
        this.type = Objects.requireNonNull(type, "type must not be null");
        this.status = Objects.requireNonNull(status, "status must not be null");
        this.description = description;
    }

    public static Line create(LineId id, String number, LineType type, String description) {
        return new Line(id, number, type, LineStatus.ACTIVE, description);
    }

    public static Line reconstruct(LineId id, String number, LineType type, LineStatus status, String description) {
        return new Line(id, number, type, status, description);
    }

    public Line withDetails(String newNumber, LineType newType, String newDescription) {
        return new Line(id, newNumber, newType, status, newDescription);
    }

    public Line withStatus(LineStatus newStatus) {
        return new Line(id, number, type, newStatus, description);
    }

    private static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return value;
    }

    public LineId getId() {
        return id;
    }

    public String getNumber() {
        return number;
    }

    public LineType getType() {
        return type;
    }

    public LineStatus getStatus() {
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
        return o instanceof Line other && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
