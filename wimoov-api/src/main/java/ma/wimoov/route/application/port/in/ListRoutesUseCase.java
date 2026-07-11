package ma.wimoov.route.application.port.in;

import ma.wimoov.route.application.dto.RouteView;
import ma.wimoov.route.application.query.ListRoutesQuery;
import ma.wimoov.shared.domain.pagination.Page;

public interface ListRoutesUseCase {

    Page<RouteView> listRoutes(ListRoutesQuery query);
}
