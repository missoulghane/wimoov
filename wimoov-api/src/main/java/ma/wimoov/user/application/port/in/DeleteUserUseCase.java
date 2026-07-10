package ma.wimoov.user.application.port.in;

import ma.wimoov.user.application.command.DeleteUserCommand;

public interface DeleteUserUseCase {

    void delete(DeleteUserCommand command);
}
