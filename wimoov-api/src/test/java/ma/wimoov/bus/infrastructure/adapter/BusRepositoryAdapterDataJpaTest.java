package ma.wimoov.bus.infrastructure.adapter;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;

import ma.wimoov.bus.domain.model.Bus;
import ma.wimoov.bus.domain.valueobject.BusId;
import ma.wimoov.bus.domain.valueobject.BusStatus;
import ma.wimoov.bus.domain.valueobject.BusType;
import ma.wimoov.bus.infrastructure.mapper.BusPersistenceMapperImpl;
import ma.wimoov.shared.infrastructure.configuration.JpaAuditingConfiguration;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import({BusRepositoryAdapter.class, BusPersistenceMapperImpl.class, JpaAuditingConfiguration.class})
class BusRepositoryAdapterDataJpaTest {

    @Autowired
    private BusRepositoryAdapter adapter;

    @Test
    void saves_and_finds_a_bus_by_id() {
        Bus bus = Bus.create(BusId.newId(), "12", BusType.STANDARD, "line 12");

        adapter.save(bus);

        assertThat(adapter.findById(bus.getId())).isPresent().get().extracting(Bus::getNumber).isEqualTo("12");
    }

    @Test
    void existsByNumber_reflects_persisted_state() {
        assertThat(adapter.existsByNumber("42")).isFalse();

        adapter.save(Bus.create(BusId.newId(), "42", BusType.EXPRESS, null));

        assertThat(adapter.existsByNumber("42")).isTrue();
    }

    @Test
    void updating_a_bus_changes_status_without_duplicating() {
        Bus bus = Bus.create(BusId.newId(), "12", BusType.STANDARD, "line 12");
        adapter.save(bus);

        adapter.save(bus.withStatus(BusStatus.SUSPENDED));

        Bus reloaded = adapter.findById(bus.getId()).orElseThrow();
        assertThat(reloaded.getStatus()).isEqualTo(BusStatus.SUSPENDED);
    }

    @Test
    void deleteById_removes_the_bus() {
        Bus bus = Bus.create(BusId.newId(), "12", BusType.STANDARD, "line 12");
        adapter.save(bus);

        adapter.deleteById(bus.getId());

        assertThat(adapter.findById(bus.getId())).isEmpty();
    }
}
