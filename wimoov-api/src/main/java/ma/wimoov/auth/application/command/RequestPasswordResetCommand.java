package ma.wimoov.auth.application.command;

import ma.wimoov.shared.domain.valueobject.EmailVO;

public record RequestPasswordResetCommand(EmailVO email) {
}
