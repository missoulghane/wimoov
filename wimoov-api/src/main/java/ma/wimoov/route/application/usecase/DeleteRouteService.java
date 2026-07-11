package ma.wimoov.route.application.usecase;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import ma.wimoov.route.application.command.DeleteRouteCommand;
import ma.wimoov.route.application.port.in.DeleteRouteUseCase;
import ma.wimoov.route.domain.exception.RouteNotFoundException;
import ma.wimoov.route.domain.repository.RouteRepository;

@Component
public class DeleteRouteService implements DeleteRouteUseCase {

    private final RouteRepository routeRepository;

    public DeleteRouteService(RouteRepository routeRepository) {
        this.routeRepository = routeRepository;
    }

    @Override
    @Transactional
    public void delete(DeleteRouteCommand command) {
        if (routeRepository.findById(command.id()).isEmpty()) {
            throw new RouteNotFoundException(command.id());
        }
        routeRepository.deleteById(command.id());
    }
}
