package ma.wimoov.route.infrastructure.persistence;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RouteJpaRepository extends JpaRepository<RouteEntity, UUID> {

    Optional<RouteEntity> findByLineIdAndDirection(UUID lineId, String direction);

    Page<RouteEntity> findByLineId(UUID lineId, Pageable pageable);
}
