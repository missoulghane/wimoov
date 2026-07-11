package ma.wimoov.stop.infrastructure.mapper;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

import org.mapstruct.Mapper;

import ma.wimoov.line.domain.valueobject.LineId;
import ma.wimoov.stop.domain.model.Stop;
import ma.wimoov.stop.domain.valueobject.Location;
import ma.wimoov.stop.domain.valueobject.StopId;
import ma.wimoov.stop.infrastructure.persistence.StopEntity;

@Mapper(componentModel = "spring")
public interface StopPersistenceMapper {

    default StopEntity toEntity(Stop stop) {
        return toEntity(stop, new StopEntity());
    }

    /**
     * Populates an existing (possibly already-managed) entity instance rather than
     * always allocating a new one - see UserPersistenceMapper for why.
     */
    default StopEntity toEntity(Stop stop, StopEntity entity) {
        entity.setId(stop.getId().asUuid());
        entity.setName(stop.getName());
        entity.setLatitude(stop.getLocation().latitude());
        entity.setLongitude(stop.getLocation().longitude());
        entity.setServedLines(stop.getServedLines().stream().map(LineId::asUuid).collect(Collectors.toSet()));
        entity.setEquipment(new HashSet<>(stop.getEquipment()));
        return entity;
    }

    default Stop toDomain(StopEntity entity) {
        Set<LineId> servedLines = entity.getServedLines().stream().map(LineId::of).collect(Collectors.toSet());
        return Stop.reconstruct(
                StopId.of(entity.getId()),
                entity.getName(),
                new Location(entity.getLatitude(), entity.getLongitude()),
                servedLines,
                Set.copyOf(entity.getEquipment()));
    }
}
