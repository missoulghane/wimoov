package ma.wimoov.user.application.usecase;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import ma.wimoov.shared.application.port.out.PasswordEncoderPort;
import ma.wimoov.shared.domain.valueobject.HashedPassword;
import ma.wimoov.user.application.command.ChangePasswordCommand;
import ma.wimoov.user.application.port.in.ChangePasswordUseCase;
import ma.wimoov.user.domain.exception.InvalidCurrentPasswordException;
import ma.wimoov.user.domain.exception.UserNotFoundException;
import ma.wimoov.user.domain.model.User;
import ma.wimoov.user.domain.repository.UserRepository;

@Component
public class ChangePasswordService implements ChangePasswordUseCase {

    private final UserRepository userRepository;
    private final PasswordEncoderPort passwordEncoderPort;

    public ChangePasswordService(UserRepository userRepository, PasswordEncoderPort passwordEncoderPort) {
        this.userRepository = userRepository;
        this.passwordEncoderPort = passwordEncoderPort;
    }

    @Override
    @Transactional
    public void changePassword(ChangePasswordCommand command) {
        User user = userRepository.findById(command.userId())
                .orElseThrow(() -> new UserNotFoundException(command.userId()));
        if (!passwordEncoderPort.matches(command.currentPassword(), user.getPassword())) {
            throw new InvalidCurrentPasswordException();
        }
        HashedPassword newHashedPassword = passwordEncoderPort.encode(command.newPassword());
        userRepository.save(user.withPassword(newHashedPassword));
    }
}
