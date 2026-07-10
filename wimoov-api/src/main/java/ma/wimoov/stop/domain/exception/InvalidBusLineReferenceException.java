package ma.wimoov.stop.domain.exception;

import ma.wimoov.bus.domain.valueobject.BusId;
import ma.wimoov.shared.exception.BusinessException;

public class InvalidBusLineReferenceException extends BusinessException {

    public InvalidBusLineReferenceException(BusId busId) {
        super("No bus line exists with id: " + busId);
    }
}
