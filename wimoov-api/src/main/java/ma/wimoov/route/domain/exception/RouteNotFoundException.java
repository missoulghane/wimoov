package ma.wimoov.route.domain.exception;

import ma.wimoov.route.domain.valueobject.RouteId;
import ma.wimoov.shared.exception.ResourceNotFoundException;

public class RouteNotFoundException extends ResourceNotFoundException {

    public RouteNotFoundException(RouteId id) {
        super("Route not found with id: " + id);
    }
}
