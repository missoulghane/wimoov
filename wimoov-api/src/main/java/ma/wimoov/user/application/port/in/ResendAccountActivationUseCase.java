package ma.wimoov.user.application.port.in;

import ma.wimoov.user.application.command.ResendAccountActivationCommand;

public interface ResendAccountActivationUseCase {

    void resend(ResendAccountActivationCommand command);
}
