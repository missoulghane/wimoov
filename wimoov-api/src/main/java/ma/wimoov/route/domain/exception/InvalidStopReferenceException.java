package ma.wimoov.route.domain.exception;

import ma.wimoov.shared.exception.BusinessException;
import ma.wimoov.stop.domain.valueobject.StopId;

public class InvalidStopReferenceException extends BusinessException {

    public InvalidStopReferenceException(StopId stopId) {
        super("No stop exists with id: " + stopId);
    }
}
