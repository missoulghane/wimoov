package ma.wimoov.route.infrastructure.adapter;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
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
import ma.wimoov.route.domain.model.Route;
import ma.wimoov.route.domain.model.RouteStop;
import ma.wimoov.route.domain.valueobject.RouteId;
import ma.wimoov.route.infrastructure.mapper.RoutePersistenceMapperImpl;
import ma.wimoov.shared.infrastructure.configuration.JpaAuditingConfiguration;
import ma.wimoov.stop.domain.model.Stop;
import ma.wimoov.stop.domain.valueobject.Location;
import ma.wimoov.stop.domain.valueobject.StopEquipment;
import ma.wimoov.stop.domain.valueobject.StopId;
import ma.wimoov.stop.infrastructure.mapper.StopPersistenceMapperImpl;
import ma.wimoov.stop.infrastructure.persistence.StopJpaRepository;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import({RouteRepositoryAdapter.class, RoutePersistenceMapperImpl.class, LinePersistenceMapperImpl.class,
        StopPersistenceMapperImpl.class, JpaAuditingConfiguration.class})
class RouteRepositoryAdapterDataJpaTest {

    @Autowired
    private RouteRepositoryAdapter adapter;

    @Autowired
    private LineJpaRepository lineJpaRepository;

    @Autowired
    private LinePersistenceMapperImpl lineMapper;

    @Autowired
    private StopJpaRepository stopJpaRepository;

    @Autowired
    private StopPersistenceMapperImpl stopMapper;

    private LineId persistLine() {
        Line line = Line.create(LineId.newId(), "9", LineType.STANDARD, "line 9");
        lineJpaRepository.save(lineMapper.toEntity(line));
        return line.getId();
    }

    private StopId persistStop(String name) {
        Stop stop = Stop.create(StopId.newId(), name, new Location(0, 0), Set.of(), Set.of(StopEquipment.BENCH));
        stopJpaRepository.save(stopMapper.toEntity(stop));
        return stop.getId();
    }

    @Test
    void saves_and_finds_a_route_preserving_stop_order() {
        LineId lineId = persistLine();
        StopId first = persistStop("Centre ville");
        StopId second = persistStop("Corniche");
        StopId third = persistStop("Plage");
        List<RouteStop> stops = List.of(
                new RouteStop(first, null, null),
                new RouteStop(second, 300, 1200.0),
                new RouteStop(third, 240, 900.0));
        Route route = Route.create(RouteId.newId(), lineId, "Route 1", first, third, stops);

        adapter.save(route);

        Route reloaded = adapter.findById(route.getId()).orElseThrow();
        assertThat(reloaded.getStops()).extracting(RouteStop::stopId).containsExactly(first, second, third);
        assertThat(reloaded.getStops().get(1).timeFromPreviousSeconds()).isEqualTo(300);
    }

    @Test
    void findByLineIdAndDirection_reflects_persisted_state() {
        LineId lineId = persistLine();
        StopId first = persistStop("Centre ville");
        StopId second = persistStop("Plage");
        Route route = Route.create(RouteId.newId(), lineId, "Route 1", first, second,
                List.of(new RouteStop(first, null, null), new RouteStop(second, 120, 500.0)));

        assertThat(adapter.findByLineIdAndDirection(lineId, "Route 1")).isEmpty();

        adapter.save(route);

        assertThat(adapter.findByLineIdAndDirection(lineId, "Route 1")).isPresent();
    }

    @Test
    void deleteById_removes_the_route_and_its_stops() {
        LineId lineId = persistLine();
        StopId first = persistStop("Centre ville");
        StopId second = persistStop("Plage");
        Route route = Route.create(RouteId.newId(), lineId, "Route 1", first, second,
                List.of(new RouteStop(first, null, null), new RouteStop(second, 120, 500.0)));
        adapter.save(route);

        adapter.deleteById(route.getId());

        assertThat(adapter.findById(route.getId())).isEmpty();
    }
}
