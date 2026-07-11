package ma.wimoov.route.domain.repository;

import java.util.Optional;

import ma.wimoov.line.domain.valueobject.LineId;
import ma.wimoov.route.domain.model.Route;
import ma.wimoov.route.domain.valueobject.RouteId;
import ma.wimoov.shared.domain.pagination.Page;
import ma.wimoov.shared.domain.pagination.PageRequest;

public interface RouteRepository {

    Route save(Route route);

    Optional<Route> findById(RouteId id);

    Optional<Route> findByLineIdAndDirection(LineId lineId, String direction);

    Page<Route> findAll(PageRequest pageRequest);

    Page<Route> findByLineId(LineId lineId, PageRequest pageRequest);

    void deleteById(RouteId id);
}
