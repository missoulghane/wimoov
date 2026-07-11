package ma.wimoov.route.domain.exception;

import ma.wimoov.line.domain.valueobject.LineId;
import ma.wimoov.shared.exception.BusinessException;

public class InvalidLineReferenceException extends BusinessException {

    public InvalidLineReferenceException(LineId lineId) {
        super("No line exists with id: " + lineId);
    }
}
