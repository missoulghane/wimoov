package ma.wimoov.user.application.port.in;

import ma.wimoov.user.application.command.ResendVerificationCommand;

public interface ResendVerificationUseCase {

    void resend(ResendVerificationCommand command);
}
