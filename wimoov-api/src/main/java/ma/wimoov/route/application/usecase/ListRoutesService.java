package ma.wimoov.route.application.usecase;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import ma.wimoov.route.application.dto.RouteView;
import ma.wimoov.route.application.port.in.ListRoutesUseCase;
import ma.wimoov.route.application.query.ListRoutesQuery;
import ma.wimoov.route.domain.model.Route;
import ma.wimoov.route.domain.repository.RouteRepository;
import ma.wimoov.shared.domain.pagination.Page;

@Component
public class ListRoutesService implements ListRoutesUseCase {

    private final RouteRepository routeRepository;

    public ListRoutesService(RouteRepository routeRepository) {
        this.routeRepository = routeRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<RouteView> listRoutes(ListRoutesQuery query) {
        Page<Route> page = query.lineIdFilter() != null
                ? routeRepository.findByLineId(query.lineIdFilter(), query.pageRequest())
                : routeRepository.findAll(query.pageRequest());
        return page.map(RouteView::from);
    }
}
