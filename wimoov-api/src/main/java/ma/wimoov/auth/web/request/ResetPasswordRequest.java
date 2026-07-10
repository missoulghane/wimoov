package ma.wimoov.auth.web.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import ma.wimoov.shared.domain.valueobject.RawPassword;

public record ResetPasswordRequest(
        @NotBlank String token,
        @NotBlank @Size(min = RawPassword.MIN_LENGTH) String newPassword) {
}
