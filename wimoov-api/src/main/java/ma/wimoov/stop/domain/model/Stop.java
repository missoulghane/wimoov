package ma.wimoov.stop.domain.model;

import java.util.Objects;
import java.util.Set;

import ma.wimoov.line.domain.valueobject.LineId;
import ma.wimoov.stop.domain.valueobject.Location;
import ma.wimoov.stop.domain.valueobject.StopEquipment;
import ma.wimoov.stop.domain.valueobject.StopId;

/**
 * Bus stop reference aggregate. Immutable; entity semantics (equals/hashCode by id).
 * Served lines are referenced by LineId only (rule 2: identity via id VO, never by
 * direct object reference to another aggregate).
 */
public final class Stop {

    private final StopId id;
    private final String name;
    private final Location location;
    private final Set<LineId> servedLines;
    private final Set<StopEquipment> equipment;

    private Stop(StopId id, String name, Location location, Set<LineId> servedLines, Set<StopEquipment> equipment) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.name = requireNonBlank(name, "name");
        this.location = Objects.requireNonNull(location, "location must not be null");
        this.servedLines = Set.copyOf(Objects.requireNonNull(servedLines, "servedLines must not be null"));
        this.equipment = Set.copyOf(Objects.requireNonNull(equipment, "equipment must not be null"));
    }

    public static Stop create(StopId id, String name, Location location, Set<LineId> servedLines,
                               Set<StopEquipment> equipment) {
        return new Stop(id, name, location, servedLines, equipment);
    }

    public static Stop reconstruct(StopId id, String name, Location location, Set<LineId> servedLines,
                                    Set<StopEquipment> equipment) {
        return new Stop(id, name, location, servedLines, equipment);
    }

    public Stop withDetails(String newName, Location newLocation, Set<StopEquipment> newEquipment) {
        return new Stop(id, newName, newLocation, servedLines, newEquipment);
    }

    public Stop withServedLines(Set<LineId> newServedLines) {
        return new Stop(id, name, location, newServedLines, equipment);
    }

    private static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return value;
    }

    public StopId getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Location getLocation() {
        return location;
    }

    public Set<LineId> getServedLines() {
        return servedLines;
    }

    public Set<StopEquipment> getEquipment() {
        return equipment;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        return o instanceof Stop other && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
