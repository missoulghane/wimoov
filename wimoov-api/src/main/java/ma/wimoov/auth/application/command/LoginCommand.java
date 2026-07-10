package ma.wimoov.auth.application.command;

import ma.wimoov.shared.domain.valueobject.EmailVO;
import ma.wimoov.shared.domain.valueobject.RawPassword;

public record LoginCommand(EmailVO email, RawPassword password) {
}
