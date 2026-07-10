package ma.wimoov.user.domain.exception;

import ma.wimoov.shared.exception.ResourceNotFoundException;
import ma.wimoov.user.domain.valueobject.UserId;

public class UserNotFoundException extends ResourceNotFoundException {

    public UserNotFoundException(UserId id) {
        super("User not found with id: " + id);
    }

    public UserNotFoundException(String message) {
        super(message);
    }
}
