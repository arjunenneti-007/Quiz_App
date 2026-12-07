package com.quizmanagement.service;

import com.quizmanagement.entity.EmailVerificationToken;
import com.quizmanagement.entity.User;
import com.quizmanagement.enums.TokenPurpose;
import com.quizmanagement.exception.BadRequestException;
import com.quizmanagement.exception.TooManyRequestsException;
import com.quizmanagement.repository.EmailVerificationTokenRepository;
import com.quizmanagement.util.HashUtil;
import com.quizmanagement.util.OtpGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class OtpService {

    private final EmailVerificationTokenRepository tokenRepository;

    @Value("${app.otp.expiration-minutes:10}")
    private int otpExpirationMinutes;

    @Value("${app.otp.max-attempts:5}")
    private int maxAttempts;

    @Value("${app.otp.resend-cooldown-seconds:60}")
    private long resendCooldownSeconds;

    @Value("${app.invitation.expiration-hours:48}")
    private int invitationExpirationHours;

    @Value("${app.password-reset.expiration-minutes:30}")
    private int passwordResetExpirationMinutes;

    @Transactional
    public String issueOtp(User user, boolean enforceCooldown) {
        if (enforceCooldown) {
            tokenRepository.findTopByUserIdAndPurposeAndInvalidatedFalseOrderByCreatedAtDesc(
                    user.getId(), TokenPurpose.REGISTER_OTP
            ).ifPresent(existing -> {
                long elapsedSeconds = Duration.between(existing.getCreatedAt(), Instant.now()).getSeconds();
                if (elapsedSeconds < resendCooldownSeconds) {
                    long remaining = resendCooldownSeconds - elapsedSeconds;
                    throw new TooManyRequestsException("Please wait " + remaining + " seconds before requesting a new OTP");
                }
            });
        }

        tokenRepository.invalidateActiveTokens(user.getId(), TokenPurpose.REGISTER_OTP);

        String rawOtp = OtpGenerator.generateSixDigitOtp();
        EmailVerificationToken token = EmailVerificationToken.builder()
                .user(user)
                .tokenHash(HashUtil.sha256(rawOtp))
                .purpose(TokenPurpose.REGISTER_OTP)
                .expiresAt(LocalDateTime.now().plusMinutes(otpExpirationMinutes))
                .attemptsCount(0)
                .invalidated(false)
                .build();
        tokenRepository.save(token);
        return rawOtp;
    }

    @Transactional(noRollbackFor = {BadRequestException.class, TooManyRequestsException.class})
    public void verifyOtp(User user, String rawOtp) {
        EmailVerificationToken token = tokenRepository
                .findTopByUserIdAndPurposeAndInvalidatedFalseOrderByCreatedAtDesc(user.getId(), TokenPurpose.REGISTER_OTP)
                .orElseThrow(() -> new BadRequestException("No active OTP found. Please request a new code."));

        if (token.getVerifiedAt() != null) {
            throw new BadRequestException("This OTP has already been used.");
        }
        if (LocalDateTime.now().isAfter(token.getExpiresAt())) {
            token.setInvalidated(true);
            tokenRepository.save(token);
            throw new BadRequestException("OTP has expired. Please request a new verification code.");
        }
        if (token.getAttemptsCount() >= maxAttempts) {
            token.setInvalidated(true);
            tokenRepository.save(token);
            throw new TooManyRequestsException("Too many failed OTP attempts. Please request a new code.");
        }

        if (!HashUtil.matchesSha256(rawOtp, token.getTokenHash())) {
            int nextCount = token.getAttemptsCount() + 1;
            token.setAttemptsCount(nextCount);
            if (nextCount >= maxAttempts) {
                token.setInvalidated(true);
                tokenRepository.save(token);
                throw new TooManyRequestsException("Too many failed OTP attempts. Please request a new code.");
            }
            tokenRepository.save(token);
            throw new BadRequestException("Invalid OTP code.");
        }

        token.setVerifiedAt(LocalDateTime.now());
        token.setInvalidated(true);
        tokenRepository.save(token);
    }

    @Transactional
    public String issueSecureLinkToken(User user, TokenPurpose purpose) {
        tokenRepository.invalidateActiveTokens(user.getId(), purpose);

        String rawToken = OtpGenerator.generateSecureToken();
        LocalDateTime expiresAt = purpose == TokenPurpose.FACULTY_INVITE
                ? LocalDateTime.now().plusHours(invitationExpirationHours)
                : LocalDateTime.now().plusMinutes(passwordResetExpirationMinutes);

        EmailVerificationToken token = EmailVerificationToken.builder()
                .user(user)
                .tokenHash(HashUtil.sha256(rawToken))
                .purpose(purpose)
                .expiresAt(expiresAt)
                .attemptsCount(0)
                .invalidated(false)
                .build();
        tokenRepository.save(token);
        return rawToken;
    }

    @Transactional
    public User consumeSecureLinkToken(String rawToken, TokenPurpose purpose) {
        String hash = HashUtil.sha256(rawToken);
        EmailVerificationToken token = tokenRepository
                .findByTokenHashAndPurposeAndInvalidatedFalse(hash, purpose)
                .orElseThrow(() -> new BadRequestException("Invalid or already used token."));

        if (token.getVerifiedAt() != null || LocalDateTime.now().isAfter(token.getExpiresAt())) {
            token.setInvalidated(true);
            tokenRepository.save(token);
            throw new BadRequestException("Token has expired or is no longer valid.");
        }

        token.setVerifiedAt(LocalDateTime.now());
        token.setInvalidated(true);
        tokenRepository.save(token);
        return token.getUser();
    }

    public int getOtpExpirationMinutes() {
        return otpExpirationMinutes;
    }

    public int getInvitationExpirationHours() {
        return invitationExpirationHours;
    }

    public int getPasswordResetExpirationMinutes() {
        return passwordResetExpirationMinutes;
    }
}
