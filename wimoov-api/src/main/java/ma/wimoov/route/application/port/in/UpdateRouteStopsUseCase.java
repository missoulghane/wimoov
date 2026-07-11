package ma.wimoov.route.application.port.in;

import ma.wimoov.route.application.command.UpdateRouteStopsCommand;
import ma.wimoov.route.application.dto.RouteView;

public interface UpdateRouteStopsUseCase {

    RouteView updateStops(UpdateRouteStopsCommand command);
}
