package ma.wimoov.line.domain.exception;

import ma.wimoov.shared.exception.BusinessException;

public class LineNumberAlreadyExistsException extends BusinessException {

    public LineNumberAlreadyExistsException(String number) {
        super("A line already exists with number: " + number);
    }
}
