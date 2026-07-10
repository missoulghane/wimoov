package ma.wimoov.user.domain.exception;

import ma.wimoov.shared.exception.BusinessException;

public class InvalidVerificationTokenException extends BusinessException {

    public InvalidVerificationTokenException(String message) {
        super(message);
    }
}
