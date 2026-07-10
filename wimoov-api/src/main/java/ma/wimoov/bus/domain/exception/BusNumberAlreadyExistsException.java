package ma.wimoov.bus.domain.exception;

import ma.wimoov.shared.exception.BusinessException;

public class BusNumberAlreadyExistsException extends BusinessException {

    public BusNumberAlreadyExistsException(String number) {
        super("A bus line already exists with number: " + number);
    }
}
