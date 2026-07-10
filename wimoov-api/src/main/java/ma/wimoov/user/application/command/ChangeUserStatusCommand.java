package ma.wimoov.user.application.command;

import ma.wimoov.user.domain.valueobject.UserId;

public record ChangeUserStatusCommand(UserId id, boolean enabled) {
}
