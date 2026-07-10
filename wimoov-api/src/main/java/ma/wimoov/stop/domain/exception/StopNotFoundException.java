package ma.wimoov.stop.domain.exception;

import ma.wimoov.shared.exception.ResourceNotFoundException;
import ma.wimoov.stop.domain.valueobject.StopId;

public class StopNotFoundException extends ResourceNotFoundException {

    public StopNotFoundException(StopId id) {
        super("Stop not found with id: " + id);
    }
}
