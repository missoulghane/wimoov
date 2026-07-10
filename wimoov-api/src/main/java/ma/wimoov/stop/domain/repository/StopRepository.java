package ma.wimoov.stop.domain.repository;

import java.util.Optional;

import ma.wimoov.shared.domain.pagination.Page;
import ma.wimoov.shared.domain.pagination.PageRequest;
import ma.wimoov.stop.domain.model.Stop;
import ma.wimoov.stop.domain.valueobject.StopId;

public interface StopRepository {

    Stop save(Stop stop);

    Optional<Stop> findById(StopId id);

    Page<Stop> findAll(PageRequest pageRequest);

    void deleteById(StopId id);
}
