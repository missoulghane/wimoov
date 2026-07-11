package ma.wimoov.route.application.port.in;

import ma.wimoov.route.application.command.DeleteRouteCommand;

public interface DeleteRouteUseCase {

    void delete(DeleteRouteCommand command);
}
