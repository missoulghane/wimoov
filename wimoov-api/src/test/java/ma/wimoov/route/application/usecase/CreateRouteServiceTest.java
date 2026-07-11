package ma.wimoov.route.application.usecase;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ma.wimoov.line.domain.valueobject.LineId;
import ma.wimoov.route.application.command.CreateRouteCommand;
import ma.wimoov.route.application.port.out.LineLookupPort;
import ma.wimoov.route.application.port.out.StopLookupPort;
import ma.wimoov.route.domain.exception.InvalidLineReferenceException;
import ma.wimoov.route.domain.exception.InvalidStopReferenceException;
import ma.wimoov.route.domain.exception.RouteDirectionAlreadyExistsException;
import ma.wimoov.route.domain.model.Route;
import ma.wimoov.route.domain.model.RouteStop;
import ma.wimoov.route.domain.repository.RouteRepository;
import ma.wimoov.route.domain.valueobject.RouteId;
import ma.wimoov.stop.domain.valueobject.StopId;

/**
 * Verifies the cross-feature validations (rule 5): a route must not reference a
 * line or a stop that does not exist, checked via LineLookupPort/StopLookupPort
 * (each implemented by an adapter calling the target feature's public use case).
 */
@ExtendWith(MockitoExtension.class)
class CreateRouteServiceTest {

    @Mock
    private RouteRepository routeRepository;

    @Mock
    private LineLookupPort lineLookupPort;

    @Mock
    private StopLookupPort stopLookupPort;

    private static List<RouteStop> twoStops(StopId origin, StopId destination) {
        return List.of(new RouteStop(origin, null, null), new RouteStop(destination, 120, 500.0));
    }

    @Test
    void rejects_a_route_referencing_an_unknown_line() {
        LineId unknownLine = LineId.newId();
        StopId origin = StopId.newId();
        StopId destination = StopId.newId();
        when(lineLookupPort.exists(unknownLine)).thenReturn(false);

        CreateRouteService service = new CreateRouteService(routeRepository, lineLookupPort, stopLookupPort);
        CreateRouteCommand command = new CreateRouteCommand(unknownLine, "Route 1", origin, destination,
                twoStops(origin, destination));

        assertThatThrownBy(() -> service.create(command)).isInstanceOf(InvalidLineReferenceException.class);
        verify(routeRepository, never()).save(any());
    }

    @Test
    void rejects_a_route_referencing_an_unknown_stop() {
        LineId lineId = LineId.newId();
        StopId origin = StopId.newId();
        StopId unknownDestination = StopId.newId();
        when(lineLookupPort.exists(lineId)).thenReturn(true);
        when(stopLookupPort.exists(origin)).thenReturn(true);
        when(stopLookupPort.exists(unknownDestination)).thenReturn(false);

        CreateRouteService service = new CreateRouteService(routeRepository, lineLookupPort, stopLookupPort);
        CreateRouteCommand command = new CreateRouteCommand(lineId, "Route 1", origin, unknownDestination,
                twoStops(origin, unknownDestination));

        assertThatThrownBy(() -> service.create(command)).isInstanceOf(InvalidStopReferenceException.class);
        verify(routeRepository, never()).save(any());
    }

    @Test
    void rejects_a_duplicate_direction_for_the_same_line() {
        LineId lineId = LineId.newId();
        StopId origin = StopId.newId();
        StopId destination = StopId.newId();
        when(lineLookupPort.exists(lineId)).thenReturn(true);
        when(stopLookupPort.exists(any())).thenReturn(true);
        when(routeRepository.findByLineIdAndDirection(lineId, "Route 1"))
                .thenReturn(Optional.of(anyExistingRoute(lineId)));

        CreateRouteService service = new CreateRouteService(routeRepository, lineLookupPort, stopLookupPort);
        CreateRouteCommand command = new CreateRouteCommand(lineId, "Route 1", origin, destination,
                twoStops(origin, destination));

        assertThatThrownBy(() -> service.create(command)).isInstanceOf(RouteDirectionAlreadyExistsException.class);
        verify(routeRepository, never()).save(any());
    }

    @Test
    void creates_a_route_when_line_and_stops_all_exist() {
        LineId lineId = LineId.newId();
        StopId origin = StopId.newId();
        StopId destination = StopId.newId();
        when(lineLookupPort.exists(lineId)).thenReturn(true);
        when(stopLookupPort.exists(any())).thenReturn(true);
        when(routeRepository.findByLineIdAndDirection(lineId, "Route 1")).thenReturn(Optional.empty());
        when(routeRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        CreateRouteService service = new CreateRouteService(routeRepository, lineLookupPort, stopLookupPort);
        CreateRouteCommand command = new CreateRouteCommand(lineId, "Route 1", origin, destination,
                twoStops(origin, destination));

        service.create(command);

        verify(routeRepository).save(any());
    }

    private static Route anyExistingRoute(LineId lineId) {
        StopId origin = StopId.newId();
        StopId destination = StopId.newId();
        return Route.create(RouteId.newId(), lineId, "Route 1", origin, destination, twoStops(origin, destination));
    }
}
