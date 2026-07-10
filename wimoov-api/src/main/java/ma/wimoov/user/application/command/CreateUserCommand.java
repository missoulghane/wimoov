package ma.wimoov.user.application.command;

import ma.wimoov.shared.domain.valueobject.EmailVO;

public record CreateUserCommand(EmailVO email, String firstName, String lastName) {
}
