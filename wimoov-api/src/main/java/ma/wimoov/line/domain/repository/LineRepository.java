package ma.wimoov.line.domain.repository;

import java.util.Optional;

import ma.wimoov.line.domain.model.Line;
import ma.wimoov.line.domain.valueobject.LineId;
import ma.wimoov.shared.domain.pagination.Page;
import ma.wimoov.shared.domain.pagination.PageRequest;

public interface LineRepository {

    Line save(Line line);

    Optional<Line> findById(LineId id);

    boolean existsByNumber(String number);

    Page<Line> findAll(PageRequest pageRequest);

    void deleteById(LineId id);
}
