package ma.wimoov.route.infrastructure.mapper;

import java.util.List;

import org.mapstruct.Mapper;

import ma.wimoov.line.domain.valueobject.LineId;
import ma.wimoov.route.domain.model.Route;
import ma.wimoov.route.domain.model.RouteStop;
import ma.wimoov.route.domain.valueobject.RouteId;
import ma.wimoov.route.infrastructure.persistence.RouteEntity;
import ma.wimoov.route.infrastructure.persistence.RouteStopEmbeddable;
import ma.wimoov.stop.domain.valueobject.StopId;

@Mapper(componentModel = "spring")
public interface RoutePersistenceMapper {

    default RouteEntity toEntity(Route route) {
        return toEntity(route, new RouteEntity());
    }

    /**
     * Populates an existing (possibly already-managed) entity instance rather than
     * always allocating a new one - see UserPersistenceMapper for why.
     */
    default RouteEntity toEntity(Route route, RouteEntity entity) {
        entity.setId(route.getId().asUuid());
        entity.setLineId(route.getLineId().asUuid());
        entity.setDirection(route.getDirection());
        entity.setOriginStopId(route.getOriginStopId().asUuid());
        entity.setDestinationStopId(route.getDestinationStopId().asUuid());
        // Mutate the existing (possibly Hibernate-managed) collection in place rather
        // than replacing it with a new list: @ElementCollection/@OrderColumn fields
        // must stay mutable for Hibernate's dirty-checking, and assigning an
        // immutable Stream.toList() result directly throws UnsupportedOperationException.
        entity.getStops().clear();
        entity.getStops().addAll(route.getStops().stream().map(this::toEmbeddable).toList());
        return entity;
    }

    default Route toDomain(RouteEntity entity) {
        List<RouteStop> stops = entity.getStops().stream().map(this::toDomain).toList();
        return Route.reconstruct(
                RouteId.of(entity.getId()),
                LineId.of(entity.getLineId()),
                entity.getDirection(),
                StopId.of(entity.getOriginStopId()),
                StopId.of(entity.getDestinationStopId()),
                stops);
    }

    private RouteStopEmbeddable toEmbeddable(RouteStop routeStop) {
        return new RouteStopEmbeddable(routeStop.stopId().asUuid(), routeStop.timeFromPreviousSeconds(),
                routeStop.distanceFromPreviousMeters());
    }

    private RouteStop toDomain(RouteStopEmbeddable embeddable) {
        return new RouteStop(StopId.of(embeddable.getStopId()), embeddable.getTimeFromPreviousSeconds(),
                embeddable.getDistanceFromPreviousMeters());
    }
}
