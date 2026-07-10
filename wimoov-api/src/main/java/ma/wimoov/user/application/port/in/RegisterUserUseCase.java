package ma.wimoov.user.application.port.in;

import ma.wimoov.user.application.command.RegisterUserCommand;
import ma.wimoov.user.domain.valueobject.UserId;

public interface RegisterUserUseCase {

    UserId register(RegisterUserCommand command);
}
