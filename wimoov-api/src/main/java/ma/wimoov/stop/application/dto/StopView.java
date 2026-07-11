package ma.wimoov.stop.application.dto;

import java.util.Set;
import java.util.stream.Collectors;

import ma.wimoov.line.domain.valueobject.LineId;
import ma.wimoov.stop.domain.model.Stop;
import ma.wimoov.stop.domain.valueobject.StopEquipment;
import ma.wimoov.stop.domain.valueobject.StopId;

public record StopView(StopId id, String name, double latitude, double longitude, Set<LineId> servedLines,
                        Set<StopEquipment> equipment) {

    public static StopView from(Stop stop) {
        return new StopView(
                stop.getId(),
                stop.getName(),
                stop.getLocation().latitude(),
                stop.getLocation().longitude(),
                stop.getServedLines().stream().collect(Collectors.toUnmodifiableSet()),
                stop.getEquipment());
    }
}
