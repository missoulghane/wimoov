package ma.wimoov.bus.infrastructure.mapper;

import org.mapstruct.Mapper;

import ma.wimoov.bus.domain.model.Bus;
import ma.wimoov.bus.domain.valueobject.BusId;
import ma.wimoov.bus.infrastructure.persistence.BusEntity;

@Mapper(componentModel = "spring")
public interface BusPersistenceMapper {

    default BusEntity toEntity(Bus bus) {
        return toEntity(bus, new BusEntity());
    }

    /**
     * Populates an existing (possibly already-managed) entity instance rather than
     * always allocating a new one - see UserPersistenceMapper for why.
     */
    default BusEntity toEntity(Bus bus, BusEntity entity) {
        entity.setId(bus.getId().asUuid());
        entity.setNumber(bus.getNumber());
        entity.setType(bus.getType());
        entity.setStatus(bus.getStatus());
        entity.setDescription(bus.getDescription());
        return entity;
    }

    default Bus toDomain(BusEntity entity) {
        return Bus.reconstruct(
                BusId.of(entity.getId()),
                entity.getNumber(),
                entity.getType(),
                entity.getStatus(),
                entity.getDescription());
    }
}
