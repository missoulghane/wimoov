package ma.wimoov.user.application.command;

import ma.wimoov.shared.domain.valueobject.EmailVO;

public record ResendVerificationCommand(EmailVO email) {
}
