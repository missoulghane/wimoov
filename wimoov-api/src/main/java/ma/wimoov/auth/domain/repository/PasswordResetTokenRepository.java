package ma.wimoov.auth.domain.repository;

import java.util.Optional;

import ma.wimoov.auth.domain.model.PasswordResetToken;
import ma.wimoov.shared.domain.valueobject.EntityId;

public interface PasswordResetTokenRepository {

    PasswordResetToken save(PasswordResetToken token);

    Optional<PasswordResetToken> findByToken(String token);

    void deleteByUserId(EntityId userId);
}
