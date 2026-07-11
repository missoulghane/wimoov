package ma.wimoov.line.domain.exception;

import ma.wimoov.line.domain.valueobject.LineId;
import ma.wimoov.shared.exception.ResourceNotFoundException;

public class LineNotFoundException extends ResourceNotFoundException {

    public LineNotFoundException(LineId id) {
        super("Line not found with id: " + id);
    }
}
