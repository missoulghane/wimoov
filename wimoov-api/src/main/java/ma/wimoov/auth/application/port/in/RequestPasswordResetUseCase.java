package ma.wimoov.auth.application.port.in;

import ma.wimoov.auth.application.command.RequestPasswordResetCommand;

public interface RequestPasswordResetUseCase {

    void requestReset(RequestPasswordResetCommand command);
}
