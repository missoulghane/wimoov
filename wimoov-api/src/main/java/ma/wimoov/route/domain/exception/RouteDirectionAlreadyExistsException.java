package ma.wimoov.route.domain.exception;

import ma.wimoov.line.domain.valueobject.LineId;
import ma.wimoov.shared.exception.BusinessException;

public class RouteDirectionAlreadyExistsException extends BusinessException {

    public RouteDirectionAlreadyExistsException(LineId lineId, String direction) {
        super("A route already exists for line " + lineId + " with direction: " + direction);
    }
}
