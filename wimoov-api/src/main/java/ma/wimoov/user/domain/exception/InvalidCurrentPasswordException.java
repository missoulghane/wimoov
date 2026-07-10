package ma.wimoov.user.domain.exception;

import ma.wimoov.shared.exception.BusinessException;

public class InvalidCurrentPasswordException extends BusinessException {

    public InvalidCurrentPasswordException() {
        super("The current password provided is incorrect");
    }
}
