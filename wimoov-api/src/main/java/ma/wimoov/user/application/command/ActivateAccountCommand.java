package ma.wimoov.user.application.command;

import ma.wimoov.shared.domain.valueobject.RawPassword;

public record ActivateAccountCommand(String token, RawPassword newPassword) {
}
