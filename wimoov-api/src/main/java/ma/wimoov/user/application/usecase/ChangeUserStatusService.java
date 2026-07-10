package ma.wimoov.user.application.usecase;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import ma.wimoov.user.application.command.ChangeUserStatusCommand;
import ma.wimoov.user.application.dto.UserView;
import ma.wimoov.user.application.port.in.ChangeUserStatusUseCase;
import ma.wimoov.user.domain.exception.UserNotFoundException;
import ma.wimoov.user.domain.model.User;
import ma.wimoov.user.domain.repository.UserRepository;

@Component
public class ChangeUserStatusService implements ChangeUserStatusUseCase {

    private final UserRepository userRepository;

    public ChangeUserStatusService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public UserView changeStatus(ChangeUserStatusCommand command) {
        User user = userRepository.findById(command.id())
                .orElseThrow(() -> new UserNotFoundException(command.id()));
        User updated = userRepository.save(command.enabled() ? user.activate() : user.deactivate());
        return UserView.from(updated);
    }
}
