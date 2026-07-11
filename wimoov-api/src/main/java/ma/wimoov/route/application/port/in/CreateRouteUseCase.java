package ma.wimoov.route.application.port.in;

import ma.wimoov.route.application.command.CreateRouteCommand;
import ma.wimoov.route.domain.valueobject.RouteId;

public interface CreateRouteUseCase {

    RouteId create(CreateRouteCommand command);
}
