package ma.wimoov.line.infrastructure.mapper;

import org.mapstruct.Mapper;

import ma.wimoov.line.domain.model.Line;
import ma.wimoov.line.domain.valueobject.LineId;
import ma.wimoov.line.infrastructure.persistence.LineEntity;

@Mapper(componentModel = "spring")
public interface LinePersistenceMapper {

    default LineEntity toEntity(Line line) {
        return toEntity(line, new LineEntity());
    }

    /**
     * Populates an existing (possibly already-managed) entity instance rather than
     * always allocating a new one - see UserPersistenceMapper for why.
     */
    default LineEntity toEntity(Line line, LineEntity entity) {
        entity.setId(line.getId().asUuid());
        entity.setNumber(line.getNumber());
        entity.setType(line.getType());
        entity.setStatus(line.getStatus());
        entity.setDescription(line.getDescription());
        return entity;
    }

    default Line toDomain(LineEntity entity) {
        return Line.reconstruct(
                LineId.of(entity.getId()),
                entity.getNumber(),
                entity.getType(),
                entity.getStatus(),
                entity.getDescription());
    }
}
