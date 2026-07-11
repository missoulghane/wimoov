package ma.wimoov.stop.infrastructure.adapter;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;

import ma.wimoov.line.domain.model.Line;
import ma.wimoov.line.domain.valueobject.LineId;
import ma.wimoov.line.domain.valueobject.LineType;
import ma.wimoov.line.infrastructure.mapper.LinePersistenceMapperImpl;
import ma.wimoov.line.infrastructure.persistence.LineJpaRepository;
import ma.wimoov.shared.infrastructure.configuration.JpaAuditingConfiguration;
import ma.wimoov.stop.domain.model.Stop;
import ma.wimoov.stop.domain.valueobject.Location;
import ma.wimoov.stop.domain.valueobject.StopEquipment;
import ma.wimoov.stop.domain.valueobject.StopId;
import ma.wimoov.stop.infrastructure.mapper.StopPersistenceMapperImpl;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import({StopRepositoryAdapter.class, StopPersistenceMapperImpl.class, LinePersistenceMapperImpl.class,
        JpaAuditingConfiguration.class})
class StopRepositoryAdapterDataJpaTest {

    @Autowired
    private StopRepositoryAdapter adapter;

    @Autowired
    private LineJpaRepository lineJpaRepository;

    @Autowired
    private LinePersistenceMapperImpl lineMapper;

    private LineId persistLine() {
        Line line = Line.create(LineId.newId(), "L1", LineType.STANDARD, "line");
        lineJpaRepository.save(lineMapper.toEntity(line));
        return line.getId();
    }

    @Test
    void saves_and_finds_a_stop_with_served_lines_and_equipment() {
        LineId line = persistLine();
        Stop stop = Stop.create(StopId.newId(), "Central", new Location(10, 20), Set.of(line), Set.of(StopEquipment.BENCH));

        adapter.save(stop);

        Stop reloaded = adapter.findById(stop.getId()).orElseThrow();
        assertThat(reloaded.getServedLines()).containsExactly(line);
        assertThat(reloaded.getEquipment()).containsExactly(StopEquipment.BENCH);
    }

    @Test
    void updating_served_lines_persists_the_change_without_duplicating() {
        Stop stop = Stop.create(StopId.newId(), "Central", new Location(0, 0), Set.of(), Set.of());
        adapter.save(stop);

        LineId line = persistLine();
        adapter.save(stop.withServedLines(Set.of(line)));

        Stop reloaded = adapter.findById(stop.getId()).orElseThrow();
        assertThat(reloaded.getServedLines()).containsExactly(line);
    }

    @Test
    void deleteById_removes_the_stop() {
        Stop stop = Stop.create(StopId.newId(), "Central", new Location(0, 0), Set.of(), Set.of());
        adapter.save(stop);

        adapter.deleteById(stop.getId());

        assertThat(adapter.findById(stop.getId())).isEmpty();
    }
}
