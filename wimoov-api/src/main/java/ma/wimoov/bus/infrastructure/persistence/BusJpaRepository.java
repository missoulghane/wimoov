package ma.wimoov.bus.infrastructure.persistence;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface BusJpaRepository extends JpaRepository<BusEntity, UUID> {

    boolean existsByNumber(String number);
}
