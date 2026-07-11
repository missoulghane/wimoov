package ma.wimoov.route.application.usecase;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import ma.wimoov.route.application.command.UpdateRouteStopsCommand;
import ma.wimoov.route.application.dto.RouteView;
import ma.wimoov.route.application.port.in.UpdateRouteStopsUseCase;
import ma.wimoov.route.application.port.out.StopLookupPort;
import ma.wimoov.route.domain.exception.InvalidStopReferenceException;
import ma.wimoov.route.domain.exception.RouteNotFoundException;
import ma.wimoov.route.domain.model.Route;
import ma.wimoov.route.domain.model.RouteStop;
import ma.wimoov.route.domain.repository.RouteRepository;

@Component
public class UpdateRouteStopsService implements UpdateRouteStopsUseCase {

    private final RouteRepository routeRepository;
    private final StopLookupPort stopLookupPort;

    public UpdateRouteStopsService(RouteRepository routeRepository, StopLookupPort stopLookupPort) {
        this.routeRepository = routeRepository;
        this.stopLookupPort = stopLookupPort;
    }

    @Override
    @Transactional
    public RouteView updateStops(UpdateRouteStopsCommand command) {
        Route route = routeRepository.findById(command.id()).orElseThrow(() -> new RouteNotFoundException(command.id()));
        for (RouteStop stop : command.stops()) {
            if (!stopLookupPort.exists(stop.stopId())) {
                throw new InvalidStopReferenceException(stop.stopId());
            }
        }
        Route updated = routeRepository.save(route.withStops(command.stops()));
        return RouteView.from(updated);
    }
}
