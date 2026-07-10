package ma.wimoov.auth.application.port.in;

import ma.wimoov.auth.application.command.RefreshTokenCommand;
import ma.wimoov.auth.application.dto.AuthTokens;

public interface RefreshTokenUseCase {

    AuthTokens refresh(RefreshTokenCommand command);
}
