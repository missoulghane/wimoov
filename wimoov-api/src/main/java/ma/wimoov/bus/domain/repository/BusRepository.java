package ma.wimoov.bus.domain.repository;

import java.util.Optional;

import ma.wimoov.bus.domain.model.Bus;
import ma.wimoov.bus.domain.valueobject.BusId;
import ma.wimoov.shared.domain.pagination.Page;
import ma.wimoov.shared.domain.pagination.PageRequest;

public interface BusRepository {

    Bus save(Bus bus);

    Optional<Bus> findById(BusId id);

    boolean existsByNumber(String number);

    Page<Bus> findAll(PageRequest pageRequest);

    void deleteById(BusId id);
}
