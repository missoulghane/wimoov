package ma.wimoov.route.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.Test;

import ma.wimoov.line.domain.valueobject.LineId;
import ma.wimoov.route.domain.valueobject.RouteId;
import ma.wimoov.stop.domain.valueobject.StopId;

class RouteTest {

    private static List<RouteStop> twoStops() {
        return List.of(
                new RouteStop(StopId.newId(), null, null),
                new RouteStop(StopId.newId(), 120, 500.0));
    }

    @Test
    void create_with_a_valid_ordered_itinerary_succeeds() {
        Route route = Route.create(RouteId.newId(), LineId.newId(), "Route 1", StopId.newId(), StopId.newId(),
                twoStops());

        assertThat(route.getStops()).hasSize(2);
    }

    @Test
    void rejects_fewer_than_two_stops() {
        List<RouteStop> singleStop = List.of(new RouteStop(StopId.newId(), null, null));

        assertThatThrownBy(() -> Route.create(RouteId.newId(), LineId.newId(), "Route 1", StopId.newId(),
                StopId.newId(), singleStop))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejects_a_first_stop_with_a_time_or_distance_from_a_previous_stop() {
        List<RouteStop> stops = List.of(
                new RouteStop(StopId.newId(), 60, null),
                new RouteStop(StopId.newId(), null, null));

        assertThatThrownBy(() -> Route.create(RouteId.newId(), LineId.newId(), "Route 1", StopId.newId(),
                StopId.newId(), stops))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void withDetails_returns_a_new_instance_with_the_same_identity_and_stops() {
        Route route = Route.create(RouteId.newId(), LineId.newId(), "Route 1", StopId.newId(), StopId.newId(),
                twoStops());

        Route renamed = route.withDetails(LineId.newId(), "Route 2", StopId.newId(), StopId.newId());

        assertThat(renamed.getDirection()).isEqualTo("Route 2");
        assertThat(renamed.getStops()).isEqualTo(route.getStops());
        assertThat(renamed).isEqualTo(route);
    }

    @Test
    void withStops_returns_a_new_instance_with_the_same_identity_and_new_stops() {
        Route route = Route.create(RouteId.newId(), LineId.newId(), "Route 1", StopId.newId(), StopId.newId(),
                twoStops());
        List<RouteStop> newStops = twoStops();

        Route updated = route.withStops(newStops);

        assertThat(updated.getStops()).isEqualTo(newStops);
        assertThat(updated).isEqualTo(route);
    }

    @Test
    void equality_is_based_on_identity() {
        RouteId id = RouteId.newId();
        Route a = Route.create(id, LineId.newId(), "Route 1", StopId.newId(), StopId.newId(), twoStops());
        Route b = Route.create(id, LineId.newId(), "Route 2", StopId.newId(), StopId.newId(), twoStops());

        assertThat(a).isEqualTo(b);
    }
}
