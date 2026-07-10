package ma.wimoov.bus.domain.model;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import ma.wimoov.bus.domain.valueobject.BusId;
import ma.wimoov.bus.domain.valueobject.BusStatus;
import ma.wimoov.bus.domain.valueobject.BusType;

class BusTest {

    @Test
    void create_starts_in_active_status() {
        Bus bus = Bus.create(BusId.newId(), "12", BusType.STANDARD, "test line");

        assertThat(bus.getStatus()).isEqualTo(BusStatus.ACTIVE);
    }

    @Test
    void withStatus_returns_a_new_instance_with_same_identity() {
        Bus bus = Bus.create(BusId.newId(), "12", BusType.STANDARD, "test line");

        Bus suspended = bus.withStatus(BusStatus.SUSPENDED);

        assertThat(suspended.getStatus()).isEqualTo(BusStatus.SUSPENDED);
        assertThat(suspended).isEqualTo(bus);
    }

    @Test
    void equality_is_based_on_identity() {
        BusId id = BusId.newId();
        Bus a = Bus.create(id, "12", BusType.STANDARD, "a");
        Bus b = Bus.create(id, "99", BusType.EXPRESS, "b");

        assertThat(a).isEqualTo(b);
    }
}
