package ma.wimoov.route.application.usecase;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import ma.wimoov.route.application.dto.RouteView;
import ma.wimoov.route.application.port.in.GetRouteUseCase;
import ma.wimoov.route.application.query.GetRouteQuery;
import ma.wimoov.route.domain.exception.RouteNotFoundException;
import ma.wimoov.route.domain.model.Route;
import ma.wimoov.route.domain.repository.RouteRepository;

@Component
public class GetRouteService implements GetRouteUseCase {

    private final RouteRepository routeRepository;

    public GetRouteService(RouteRepository routeRepository) {
        this.routeRepository = routeRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public RouteView getRoute(GetRouteQuery query) {
        Route route = routeRepository.findById(query.id()).orElseThrow(() -> new RouteNotFoundException(query.id()));
        return RouteView.from(route);
    }
}
