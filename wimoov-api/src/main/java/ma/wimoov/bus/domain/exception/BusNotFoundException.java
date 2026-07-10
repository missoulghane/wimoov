package ma.wimoov.bus.domain.exception;

import ma.wimoov.bus.domain.valueobject.BusId;
import ma.wimoov.shared.exception.ResourceNotFoundException;

public class BusNotFoundException extends ResourceNotFoundException {

    public BusNotFoundException(BusId id) {
        super("Bus not found with id: " + id);
    }
}
