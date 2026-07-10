package ma.wimoov.auth.application.usecase;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import ma.wimoov.auth.application.command.LogoutCommand;
import ma.wimoov.auth.application.port.in.LogoutUseCase;
import ma.wimoov.auth.domain.repository.RefreshTokenRepository;
import ma.wimoov.auth.domain.service.RefreshTokenSecretGenerator;

@Component
public class LogoutService implements LogoutUseCase {

    private final RefreshTokenRepository refreshTokenRepository;
    private final RefreshTokenSecretGenerator secretGenerator;

    public LogoutService(RefreshTokenRepository refreshTokenRepository, RefreshTokenSecretGenerator secretGenerator) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.secretGenerator = secretGenerator;
    }

    @Override
    @Transactional
    public void logout(LogoutCommand command) {
        String hash = secretGenerator.hash(command.refreshToken());
        refreshTokenRepository.findByTokenHash(hash).ifPresent(token -> refreshTokenRepository.save(token.revoke()));
    }
}
