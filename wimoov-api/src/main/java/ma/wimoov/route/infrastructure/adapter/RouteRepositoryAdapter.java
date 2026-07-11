package ma.wimoov.route.infrastructure.adapter;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import ma.wimoov.line.domain.valueobject.LineId;
import ma.wimoov.route.domain.model.Route;
import ma.wimoov.route.domain.repository.RouteRepository;
import ma.wimoov.route.domain.valueobject.RouteId;
import ma.wimoov.route.infrastructure.mapper.RoutePersistenceMapper;
import ma.wimoov.route.infrastructure.persistence.RouteEntity;
import ma.wimoov.route.infrastructure.persistence.RouteJpaRepository;
import ma.wimoov.shared.domain.pagination.Page;
import ma.wimoov.shared.domain.pagination.PageRequest;

@Component
public class RouteRepositoryAdapter implements RouteRepository {

    private final RouteJpaRepository jpaRepository;
    private final RoutePersistenceMapper mapper;

    public RouteRepositoryAdapter(RouteJpaRepository jpaRepository, RoutePersistenceMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Route save(Route route) {
        RouteEntity entity = jpaRepository.findById(route.getId().asUuid()).orElseGet(RouteEntity::new);
        RouteEntity saved = jpaRepository.save(mapper.toEntity(route, entity));
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Route> findById(RouteId id) {
        return jpaRepository.findById(id.asUuid()).map(mapper::toDomain);
    }

    @Override
    public Optional<Route> findByLineIdAndDirection(LineId lineId, String direction) {
        return jpaRepository.findByLineIdAndDirection(lineId.asUuid(), direction).map(mapper::toDomain);
    }

    @Override
    public Page<Route> findAll(PageRequest pageRequest) {
        Pageable pageable = Pageable.ofSize(pageRequest.pageSize()).withPage(pageRequest.pageNumber());
        org.springframework.data.domain.Page<RouteEntity> springPage = jpaRepository.findAll(pageable);
        List<Route> content = springPage.getContent().stream().map(mapper::toDomain).toList();
        return Page.of(content, pageRequest.pageNumber(), pageRequest.pageSize(), springPage.getTotalElements());
    }

    @Override
    public Page<Route> findByLineId(LineId lineId, PageRequest pageRequest) {
        Pageable pageable = Pageable.ofSize(pageRequest.pageSize()).withPage(pageRequest.pageNumber());
        org.springframework.data.domain.Page<RouteEntity> springPage =
                jpaRepository.findByLineId(lineId.asUuid(), pageable);
        List<Route> content = springPage.getContent().stream().map(mapper::toDomain).toList();
        return Page.of(content, pageRequest.pageNumber(), pageRequest.pageSize(), springPage.getTotalElements());
    }

    @Override
    public void deleteById(RouteId id) {
        jpaRepository.deleteById(id.asUuid());
    }
}
