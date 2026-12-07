package com.quizmanagement.service;

import com.quizmanagement.entity.RefreshToken;
import com.quizmanagement.entity.User;
import com.quizmanagement.enums.AccountStatus;
import com.quizmanagement.exception.UnauthorizedException;
import com.quizmanagement.repository.RefreshTokenRepository;
import com.quizmanagement.util.HashUtil;
import com.quizmanagement.util.OtpGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;

    @Value("${app.jwt.refresh-expiration-ms:604800000}")
    private long refreshExpirationMs;

    public record RotationResult(User user, String newRawRefreshToken) {
    }

    @Transactional
    public String createRefreshToken(User user) {
        String rawToken = OtpGenerator.generateSecureToken();
        RefreshToken token = RefreshToken.builder()
                .user(user)
                .tokenHash(HashUtil.sha256(rawToken))
                .expiresAt(LocalDateTime.now().plusNanos(refreshExpirationMs * 1_000_000L))
                .build();
        refreshTokenRepository.save(token);
        return rawToken;
    }

    @Transactional(noRollbackFor = UnauthorizedException.class)
    public RotationResult rotateRefreshToken(String rawToken) {
        String hash = HashUtil.sha256(rawToken);
        RefreshToken existing = refreshTokenRepository.findByTokenHash(hash)
                .orElseThrow(() -> new UnauthorizedException("Invalid refresh token"));

        User user = existing.getUser();

        // Reuse detection: if a previously revoked token is presented again, revoke all active sessions for the user
        if (existing.getRevokedAt() != null) {
            refreshTokenRepository.revokeAllActiveByUserId(user.getId(), LocalDateTime.now());
            throw new UnauthorizedException("Refresh token reuse detected. All sessions revoked.");
        }

        if (LocalDateTime.now().isAfter(existing.getExpiresAt())) {
            existing.setRevokedAt(LocalDateTime.now());
            refreshTokenRepository.save(existing);
            throw new UnauthorizedException("Refresh token expired");
        }

        if (user.getAccountStatus() != AccountStatus.ACTIVE || !user.isEmailVerified()) {
            existing.setRevokedAt(LocalDateTime.now());
            refreshTokenRepository.save(existing);
            throw new UnauthorizedException("Account is disabled or unverified");
        }

        String nextRawToken = OtpGenerator.generateSecureToken();
        String nextHash = HashUtil.sha256(nextRawToken);

        existing.setRevokedAt(LocalDateTime.now());
        existing.setReplacedByTokenHash(nextHash);
        refreshTokenRepository.save(existing);

        RefreshToken replacement = RefreshToken.builder()
                .user(user)
                .tokenHash(nextHash)
                .expiresAt(LocalDateTime.now().plusNanos(refreshExpirationMs * 1_000_000L))
                .build();
        refreshTokenRepository.save(replacement);

        return new RotationResult(user, nextRawToken);
    }

    @Transactional
    public void revokeToken(String rawToken) {
        if (rawToken == null || rawToken.isBlank()) {
            return;
        }
        String hash = HashUtil.sha256(rawToken);
        refreshTokenRepository.findByTokenHash(hash).ifPresent(token -> {
            if (token.getRevokedAt() == null) {
                token.setRevokedAt(LocalDateTime.now());
                refreshTokenRepository.save(token);
            }
        });
    }

    @Transactional
    public void revokeAllUserTokens(Long userId) {
        refreshTokenRepository.revokeAllActiveByUserId(userId, LocalDateTime.now());
    }
}
