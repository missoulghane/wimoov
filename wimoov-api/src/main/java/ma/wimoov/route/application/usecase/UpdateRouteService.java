package ma.wimoov.route.application.usecase;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import ma.wimoov.route.application.command.UpdateRouteCommand;
import ma.wimoov.route.application.dto.RouteView;
import ma.wimoov.route.application.port.in.UpdateRouteUseCase;
import ma.wimoov.route.application.port.out.LineLookupPort;
import ma.wimoov.route.application.port.out.StopLookupPort;
import ma.wimoov.route.domain.exception.InvalidLineReferenceException;
import ma.wimoov.route.domain.exception.InvalidStopReferenceException;
import ma.wimoov.route.domain.exception.RouteDirectionAlreadyExistsException;
import ma.wimoov.route.domain.exception.RouteNotFoundException;
import ma.wimoov.route.domain.model.Route;
import ma.wimoov.route.domain.repository.RouteRepository;

@Component
public class UpdateRouteService implements UpdateRouteUseCase {

    private final RouteRepository routeRepository;
    private final LineLookupPort lineLookupPort;
    private final StopLookupPort stopLookupPort;

    public UpdateRouteService(RouteRepository routeRepository, LineLookupPort lineLookupPort,
                               StopLookupPort stopLookupPort) {
        this.routeRepository = routeRepository;
        this.lineLookupPort = lineLookupPort;
        this.stopLookupPort = stopLookupPort;
    }

    @Override
    @Transactional
    public RouteView update(UpdateRouteCommand command) {
        Route route = routeRepository.findById(command.id()).orElseThrow(() -> new RouteNotFoundException(command.id()));
        if (!lineLookupPort.exists(command.lineId())) {
            throw new InvalidLineReferenceException(command.lineId());
        }
        if (!stopLookupPort.exists(command.originStopId())) {
            throw new InvalidStopReferenceException(command.originStopId());
        }
        if (!stopLookupPort.exists(command.destinationStopId())) {
            throw new InvalidStopReferenceException(command.destinationStopId());
        }
        routeRepository.findByLineIdAndDirection(command.lineId(), command.direction())
                .filter(existing -> !existing.getId().equals(command.id()))
                .ifPresent(existing -> {
                    throw new RouteDirectionAlreadyExistsException(command.lineId(), command.direction());
                });
        Route updated = routeRepository.save(route.withDetails(
                command.lineId(), command.direction(), command.originStopId(), command.destinationStopId()));
        return RouteView.from(updated);
    }
}
