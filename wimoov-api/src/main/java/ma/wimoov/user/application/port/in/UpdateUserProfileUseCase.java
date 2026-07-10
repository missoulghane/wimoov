package ma.wimoov.user.application.port.in;

import ma.wimoov.user.application.command.UpdateUserProfileCommand;
import ma.wimoov.user.application.dto.UserView;

public interface UpdateUserProfileUseCase {

    UserView updateProfile(UpdateUserProfileCommand command);
}
