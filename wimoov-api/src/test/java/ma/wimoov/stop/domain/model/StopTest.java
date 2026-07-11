package ma.wimoov.stop.domain.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;

import org.junit.jupiter.api.Test;

import ma.wimoov.line.domain.valueobject.LineId;
import ma.wimoov.stop.domain.valueobject.Location;
import ma.wimoov.stop.domain.valueobject.StopEquipment;
import ma.wimoov.stop.domain.valueobject.StopId;

class StopTest {

    @Test
    void withServedLines_replaces_only_the_served_lines() {
        Stop stop = Stop.create(StopId.newId(), "Central", new Location(0, 0), Set.of(), Set.of(StopEquipment.BENCH));

        LineId line = LineId.newId();
        Stop updated = stop.withServedLines(Set.of(line));

        assertThat(updated.getServedLines()).containsExactly(line);
        assertThat(updated.getEquipment()).isEqualTo(stop.getEquipment());
        assertThat(updated).isEqualTo(stop);
    }

    @Test
    void location_rejects_out_of_range_coordinates() {
        org.assertj.core.api.Assertions.assertThatThrownBy(() -> new Location(200, 0))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
