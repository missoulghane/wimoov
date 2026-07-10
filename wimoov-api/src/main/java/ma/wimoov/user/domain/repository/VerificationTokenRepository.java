package ma.wimoov.user.domain.repository;

import java.util.Optional;

import ma.wimoov.user.domain.model.VerificationToken;
import ma.wimoov.user.domain.valueobject.UserId;

public interface VerificationTokenRepository {

    VerificationToken save(VerificationToken token);

    Optional<VerificationToken> findByToken(String token);

    void deleteByUserId(UserId userId);
}
