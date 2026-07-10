package ma.wimoov.user.web.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import ma.wimoov.shared.domain.valueobject.RawPassword;

public record ChangePasswordRequest(
        @NotBlank String currentPassword,
        @NotBlank @Size(min = RawPassword.MIN_LENGTH) String newPassword) {
}
