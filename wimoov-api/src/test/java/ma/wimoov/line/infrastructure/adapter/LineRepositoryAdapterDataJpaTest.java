package ma.wimoov.line.infrastructure.adapter;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;

import ma.wimoov.line.domain.model.Line;
import ma.wimoov.line.domain.valueobject.LineId;
import ma.wimoov.line.domain.valueobject.LineStatus;
import ma.wimoov.line.domain.valueobject.LineType;
import ma.wimoov.line.infrastructure.mapper.LinePersistenceMapperImpl;
import ma.wimoov.shared.infrastructure.configuration.JpaAuditingConfiguration;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import({LineRepositoryAdapter.class, LinePersistenceMapperImpl.class, JpaAuditingConfiguration.class})
class LineRepositoryAdapterDataJpaTest {

    @Autowired
    private LineRepositoryAdapter adapter;

    @Test
    void saves_and_finds_a_line_by_id() {
        Line line = Line.create(LineId.newId(), "12", LineType.STANDARD, "line 12");

        adapter.save(line);

        assertThat(adapter.findById(line.getId())).isPresent().get().extracting(Line::getNumber).isEqualTo("12");
    }

    @Test
    void existsByNumber_reflects_persisted_state() {
        assertThat(adapter.existsByNumber("42")).isFalse();

        adapter.save(Line.create(LineId.newId(), "42", LineType.EXPRESS, null));

        assertThat(adapter.existsByNumber("42")).isTrue();
    }

    @Test
    void updating_a_line_changes_status_without_duplicating() {
        Line line = Line.create(LineId.newId(), "12", LineType.STANDARD, "line 12");
        adapter.save(line);

        adapter.save(line.withStatus(LineStatus.SUSPENDED));

        Line reloaded = adapter.findById(line.getId()).orElseThrow();
        assertThat(reloaded.getStatus()).isEqualTo(LineStatus.SUSPENDED);
    }

    @Test
    void deleteById_removes_the_line() {
        Line line = Line.create(LineId.newId(), "12", LineType.STANDARD, "line 12");
        adapter.save(line);

        adapter.deleteById(line.getId());

        assertThat(adapter.findById(line.getId())).isEmpty();
    }
}
