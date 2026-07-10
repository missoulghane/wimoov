package ma.wimoov.auth.application.port.in;

import ma.wimoov.auth.application.command.LogoutCommand;

public interface LogoutUseCase {

    void logout(LogoutCommand command);
}
