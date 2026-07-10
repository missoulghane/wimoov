package ma.wimoov.user.application.port.in;

import ma.wimoov.user.application.command.ActivateAccountCommand;

public interface ActivateAccountUseCase {

    void activate(ActivateAccountCommand command);
}
