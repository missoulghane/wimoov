package ma.wimoov.auth.application.port.out;

import ma.wimoov.auth.application.dto.AuthenticatedPrincipal;
import ma.wimoov.shared.domain.valueobject.EmailVO;
import ma.wimoov.shared.domain.valueobject.RawPassword;

/**
 * Bridge to Spring Security: verifies credentials and reports back the authenticated
 * principal's id and authorities. Throws UnauthorizedException on bad credentials or
 * an unverified account.
 */
public interface AuthenticationPort {

    AuthenticatedPrincipal authenticate(EmailVO email, RawPassword rawPassword);
}
