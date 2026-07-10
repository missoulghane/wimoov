package ma.wimoov.auth.application.port.in;

import ma.wimoov.auth.application.command.ResetPasswordCommand;

public interface ResetPasswordUseCase {

    void resetPassword(ResetPasswordCommand command);
}
