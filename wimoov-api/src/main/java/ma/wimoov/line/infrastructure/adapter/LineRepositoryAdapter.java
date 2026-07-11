package ma.wimoov.line.infrastructure.adapter;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import ma.wimoov.line.domain.model.Line;
import ma.wimoov.line.domain.repository.LineRepository;
import ma.wimoov.line.domain.valueobject.LineId;
import ma.wimoov.line.infrastructure.mapper.LinePersistenceMapper;
import ma.wimoov.line.infrastructure.persistence.LineEntity;
import ma.wimoov.line.infrastructure.persistence.LineJpaRepository;
import ma.wimoov.shared.domain.pagination.Page;
import ma.wimoov.shared.domain.pagination.PageRequest;

@Component
public class LineRepositoryAdapter implements LineRepository {

    private final LineJpaRepository jpaRepository;
    private final LinePersistenceMapper mapper;

    public LineRepositoryAdapter(LineJpaRepository jpaRepository, LinePersistenceMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Line save(Line line) {
        LineEntity entity = jpaRepository.findById(line.getId().asUuid()).orElseGet(LineEntity::new);
        LineEntity saved = jpaRepository.save(mapper.toEntity(line, entity));
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Line> findById(LineId id) {
        return jpaRepository.findById(id.asUuid()).map(mapper::toDomain);
    }

    @Override
    public boolean existsByNumber(String number) {
        return jpaRepository.existsByNumber(number);
    }

    @Override
    public Page<Line> findAll(PageRequest pageRequest) {
        Pageable pageable = Pageable.ofSize(pageRequest.pageSize()).withPage(pageRequest.pageNumber());
        org.springframework.data.domain.Page<LineEntity> springPage = jpaRepository.findAll(pageable);
        List<Line> content = springPage.getContent().stream().map(mapper::toDomain).toList();
        return Page.of(content, pageRequest.pageNumber(), pageRequest.pageSize(), springPage.getTotalElements());
    }

    @Override
    public void deleteById(LineId id) {
        jpaRepository.deleteById(id.asUuid());
    }
}
