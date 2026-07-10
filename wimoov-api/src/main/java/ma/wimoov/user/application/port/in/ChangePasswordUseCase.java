package ma.wimoov.user.application.port.in;

import ma.wimoov.user.application.command.ChangePasswordCommand;

public interface ChangePasswordUseCase {

    void changePassword(ChangePasswordCommand command);
}
