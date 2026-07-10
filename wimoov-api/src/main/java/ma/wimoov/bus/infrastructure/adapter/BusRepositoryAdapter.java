package ma.wimoov.bus.infrastructure.adapter;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import ma.wimoov.bus.domain.model.Bus;
import ma.wimoov.bus.domain.repository.BusRepository;
import ma.wimoov.bus.domain.valueobject.BusId;
import ma.wimoov.bus.infrastructure.mapper.BusPersistenceMapper;
import ma.wimoov.bus.infrastructure.persistence.BusEntity;
import ma.wimoov.bus.infrastructure.persistence.BusJpaRepository;
import ma.wimoov.shared.domain.pagination.Page;
import ma.wimoov.shared.domain.pagination.PageRequest;

@Component
public class BusRepositoryAdapter implements BusRepository {

    private final BusJpaRepository jpaRepository;
    private final BusPersistenceMapper mapper;

    public BusRepositoryAdapter(BusJpaRepository jpaRepository, BusPersistenceMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Bus save(Bus bus) {
        BusEntity entity = jpaRepository.findById(bus.getId().asUuid()).orElseGet(BusEntity::new);
        BusEntity saved = jpaRepository.save(mapper.toEntity(bus, entity));
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Bus> findById(BusId id) {
        return jpaRepository.findById(id.asUuid()).map(mapper::toDomain);
    }

    @Override
    public boolean existsByNumber(String number) {
        return jpaRepository.existsByNumber(number);
    }

    @Override
    public Page<Bus> findAll(PageRequest pageRequest) {
        Pageable pageable = Pageable.ofSize(pageRequest.pageSize()).withPage(pageRequest.pageNumber());
        org.springframework.data.domain.Page<BusEntity> springPage = jpaRepository.findAll(pageable);
        List<Bus> content = springPage.getContent().stream().map(mapper::toDomain).toList();
        return Page.of(content, pageRequest.pageNumber(), pageRequest.pageSize(), springPage.getTotalElements());
    }

    @Override
    public void deleteById(BusId id) {
        jpaRepository.deleteById(id.asUuid());
    }
}
