package ma.wimoov.user.application.command;

import ma.wimoov.user.domain.valueobject.UserId;

public record UpdateUserProfileCommand(UserId userId, String firstName, String lastName) {
}
