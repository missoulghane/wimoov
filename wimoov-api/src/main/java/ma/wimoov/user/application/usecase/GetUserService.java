package ma.wimoov.user.application.usecase;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import ma.wimoov.user.application.dto.UserView;
import ma.wimoov.user.application.port.in.GetUserUseCase;
import ma.wimoov.user.application.query.GetUserQuery;
import ma.wimoov.user.domain.exception.UserNotFoundException;
import ma.wimoov.user.domain.model.User;
import ma.wimoov.user.domain.repository.UserRepository;

@Component
public class GetUserService implements GetUserUseCase {

    private final UserRepository userRepository;

    public GetUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserView getUser(GetUserQuery query) {
        User user = userRepository.findById(query.userId())
                .orElseThrow(() -> new UserNotFoundException(query.userId()));
        return UserView.from(user);
    }
}
