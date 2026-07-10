package ma.wimoov.user.application.port.in;

import ma.wimoov.user.application.command.ChangeUserStatusCommand;
import ma.wimoov.user.application.dto.UserView;

public interface ChangeUserStatusUseCase {

    UserView changeStatus(ChangeUserStatusCommand command);
}
