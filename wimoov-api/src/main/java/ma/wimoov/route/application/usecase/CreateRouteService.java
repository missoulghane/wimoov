package ma.wimoov.route.application.usecase;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import ma.wimoov.route.application.command.CreateRouteCommand;
import ma.wimoov.route.application.port.in.CreateRouteUseCase;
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

@Component
public class CreateRouteService implements CreateRouteUseCase {

    private final RouteRepository routeRepository;
    private final LineLookupPort lineLookupPort;
    private final StopLookupPort stopLookupPort;

    public CreateRouteService(RouteRepository routeRepository, LineLookupPort lineLookupPort,
                               StopLookupPort stopLookupPort) {
        this.routeRepository = routeRepository;
        this.lineLookupPort = lineLookupPort;
        this.stopLookupPort = stopLookupPort;
    }

    @Override
    @Transactional
    public RouteId create(CreateRouteCommand command) {
        if (!lineLookupPort.exists(command.lineId())) {
            throw new InvalidLineReferenceException(command.lineId());
        }
        requireStopExists(command.originStopId());
        requireStopExists(command.destinationStopId());
        for (RouteStop stop : command.stops()) {
            requireStopExists(stop.stopId());
        }
        if (routeRepository.findByLineIdAndDirection(command.lineId(), command.direction()).isPresent()) {
            throw new RouteDirectionAlreadyExistsException(command.lineId(), command.direction());
        }
        Route route = Route.create(RouteId.newId(), command.lineId(), command.direction(), command.originStopId(),
                command.destinationStopId(), command.stops());
        return routeRepository.save(route).getId();
    }

    private void requireStopExists(StopId stopId) {
        if (!stopLookupPort.exists(stopId)) {
            throw new InvalidStopReferenceException(stopId);
        }
    }
}
