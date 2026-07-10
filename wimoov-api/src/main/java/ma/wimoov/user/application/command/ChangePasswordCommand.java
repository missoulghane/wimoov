package ma.wimoov.user.application.command;

import ma.wimoov.shared.domain.valueobject.RawPassword;
import ma.wimoov.user.domain.valueobject.UserId;

public record ChangePasswordCommand(UserId userId, RawPassword currentPassword, RawPassword newPassword) {
}
