package ma.wimoov.user.domain.exception;

import ma.wimoov.shared.exception.BusinessException;

public class AccountAlreadyVerifiedException extends BusinessException {

    public AccountAlreadyVerifiedException() {
        super("Account is already activated");
    }
}
