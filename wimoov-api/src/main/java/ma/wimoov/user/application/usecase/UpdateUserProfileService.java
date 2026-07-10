package ma.wimoov.user.application.usecase;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import ma.wimoov.user.application.command.UpdateUserProfileCommand;
import ma.wimoov.user.application.dto.UserView;
import ma.wimoov.user.application.port.in.UpdateUserProfileUseCase;
import ma.wimoov.user.domain.exception.UserNotFoundException;
import ma.wimoov.user.domain.model.User;
import ma.wimoov.user.domain.repository.UserRepository;

@Component
public class UpdateUserProfileService implements UpdateUserProfileUseCase {

    private final UserRepository userRepository;

    public UpdateUserProfileService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public UserView updateProfile(UpdateUserProfileCommand command) {
        User user = userRepository.findById(command.userId())
                .orElseThrow(() -> new UserNotFoundException(command.userId()));
        User updated = userRepository.save(user.withProfile(command.firstName(), command.lastName()));
        return UserView.from(updated);
    }
}
