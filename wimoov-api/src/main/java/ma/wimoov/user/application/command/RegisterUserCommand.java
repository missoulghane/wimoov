package ma.wimoov.user.application.command;

import ma.wimoov.shared.domain.valueobject.EmailVO;
import ma.wimoov.shared.domain.valueobject.RawPassword;

public record RegisterUserCommand(EmailVO email, RawPassword password, String firstName, String lastName) {
}
