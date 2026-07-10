package ma.wimoov.auth.application.command;

import ma.wimoov.shared.domain.valueobject.RawPassword;

public record ResetPasswordCommand(String token, RawPassword newPassword) {
}
