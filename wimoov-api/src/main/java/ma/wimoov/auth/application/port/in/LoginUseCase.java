package ma.wimoov.auth.application.port.in;

import ma.wimoov.auth.application.command.LoginCommand;
import ma.wimoov.auth.application.dto.AuthTokens;

public interface LoginUseCase {

    AuthTokens login(LoginCommand command);
}
