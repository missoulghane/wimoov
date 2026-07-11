package ma.wimoov.route.application.port.in;

import ma.wimoov.route.application.dto.RouteView;
import ma.wimoov.route.application.query.GetRouteQuery;

public interface GetRouteUseCase {

    RouteView getRoute(GetRouteQuery query);
}
