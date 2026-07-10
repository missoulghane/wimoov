package ma.wimoov.user.application.port.in;

import ma.wimoov.user.application.command.VerifyAccountCommand;

public interface VerifyAccountUseCase {

    void verify(VerifyAccountCommand command);
}
