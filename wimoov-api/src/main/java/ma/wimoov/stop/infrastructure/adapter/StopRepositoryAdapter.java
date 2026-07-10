package ma.wimoov.stop.infrastructure.adapter;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import ma.wimoov.shared.domain.pagination.Page;
import ma.wimoov.shared.domain.pagination.PageRequest;
import ma.wimoov.stop.domain.model.Stop;
import ma.wimoov.stop.domain.repository.StopRepository;
import ma.wimoov.stop.domain.valueobject.StopId;
import ma.wimoov.stop.infrastructure.mapper.StopPersistenceMapper;
import ma.wimoov.stop.infrastructure.persistence.StopEntity;
import ma.wimoov.stop.infrastructure.persistence.StopJpaRepository;

@Component
public class StopRepositoryAdapter implements StopRepository {

    private final StopJpaRepository jpaRepository;
    private final StopPersistenceMapper mapper;

    public StopRepositoryAdapter(StopJpaRepository jpaRepository, StopPersistenceMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Stop save(Stop stop) {
        StopEntity entity = jpaRepository.findById(stop.getId().asUuid()).orElseGet(StopEntity::new);
        StopEntity saved = jpaRepository.save(mapper.toEntity(stop, entity));
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Stop> findById(StopId id) {
        return jpaRepository.findById(id.asUuid()).map(mapper::toDomain);
    }

    @Override
    public Page<Stop> findAll(PageRequest pageRequest) {
        Pageable pageable = Pageable.ofSize(pageRequest.pageSize()).withPage(pageRequest.pageNumber());
        org.springframework.data.domain.Page<StopEntity> springPage = jpaRepository.findAll(pageable);
        List<Stop> content = springPage.getContent().stream().map(mapper::toDomain).toList();
        return Page.of(content, pageRequest.pageNumber(), pageRequest.pageSize(), springPage.getTotalElements());
    }

    @Override
    public void deleteById(StopId id) {
        jpaRepository.deleteById(id.asUuid());
    }
}
