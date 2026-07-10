package ma.wimoov.user.application.port.in;

import ma.wimoov.user.application.command.CreateUserCommand;
import ma.wimoov.user.domain.valueobject.UserId;

public interface CreateUserUseCase {

    UserId create(CreateUserCommand command);
}
