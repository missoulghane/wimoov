package ma.wimoov.route.application.port.in;

import ma.wimoov.route.application.command.UpdateRouteCommand;
import ma.wimoov.route.application.dto.RouteView;

public interface UpdateRouteUseCase {

    RouteView update(UpdateRouteCommand command);
}
