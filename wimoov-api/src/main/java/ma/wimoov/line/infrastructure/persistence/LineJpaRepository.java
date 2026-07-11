package ma.wimoov.line.infrastructure.persistence;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface LineJpaRepository extends JpaRepository<LineEntity, UUID> {

    boolean existsByNumber(String number);
}
