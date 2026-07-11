package ma.wimoov.line.domain.model;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import ma.wimoov.line.domain.valueobject.LineId;
import ma.wimoov.line.domain.valueobject.LineStatus;
import ma.wimoov.line.domain.valueobject.LineType;

class LineTest {

    @Test
    void create_starts_in_active_status() {
        Line line = Line.create(LineId.newId(), "12", LineType.STANDARD, "test line");

        assertThat(line.getStatus()).isEqualTo(LineStatus.ACTIVE);
    }

    @Test
    void withStatus_returns_a_new_instance_with_same_identity() {
        Line line = Line.create(LineId.newId(), "12", LineType.STANDARD, "test line");

        Line suspended = line.withStatus(LineStatus.SUSPENDED);

        assertThat(suspended.getStatus()).isEqualTo(LineStatus.SUSPENDED);
        assertThat(suspended).isEqualTo(line);
    }

    @Test
    void equality_is_based_on_identity() {
        LineId id = LineId.newId();
        Line a = Line.create(id, "12", LineType.STANDARD, "a");
        Line b = Line.create(id, "99", LineType.EXPRESS, "b");

        assertThat(a).isEqualTo(b);
    }
}
