package ma.wimoov.auth.domain.exception;

import ma.wimoov.shared.exception.BusinessException;

public class InvalidPasswordResetTokenException extends BusinessException {

    public InvalidPasswordResetTokenException(String message) {
        super(message);
    }
}
