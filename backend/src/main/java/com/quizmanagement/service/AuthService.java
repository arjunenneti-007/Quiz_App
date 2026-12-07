package com.quizmanagement.service;

import com.quizmanagement.dto.auth.*;
import com.quizmanagement.entity.Role;
import com.quizmanagement.entity.User;
import com.quizmanagement.enums.AccountStatus;
import com.quizmanagement.enums.RoleName;
import com.quizmanagement.enums.TokenPurpose;
import com.quizmanagement.exception.*;
import com.quizmanagement.mapper.EntityMapper;
import com.quizmanagement.repository.CollegeEmailDomainRepository;
import com.quizmanagement.repository.RoleRepository;
import com.quizmanagement.repository.UserRepository;
import com.quizmanagement.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final CollegeEmailDomainRepository domainRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final OtpService otpService;
    private final RefreshTokenService refreshTokenService;
    private final EmailService emailService;
    private final AuditLogService auditLogService;
    private final EntityMapper mapper;

    @Value("${app.frontend-base-url:http://localhost:5173}")
    private String frontendBaseUrl;

    public record AuthSessionResult(AuthResponse authResponse, String rawRefreshToken) {
    }

    public record RegistrationResult(String message, boolean emailDispatched, String emailDetail) {
    }

    @Transactional
    public RegistrationResult registerStudent(StudentRegisterRequest request) {
        if (!request.password().equals(request.confirmPassword())) {
            throw new BadRequestException("Password and confirm password do not match");
        }

        String normalizedEmail = request.email().trim().toLowerCase(Locale.ROOT);
        String domain = extractDomain(normalizedEmail);

        if (!domainRepository.existsByDomainIgnoreCaseAndActiveTrue(domain)) {
            throw new BadRequestException("Registration is restricted to active approved college email domains");
        }

        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new ConflictException("An account with this email already exists");
        }

        Role studentRole = roleRepository.findByRoleName(RoleName.STUDENT)
                .orElseThrow(() -> new IllegalStateException("STUDENT role not initialized"));

        User user = User.builder()
                .fullName(request.fullName().trim())
                .email(normalizedEmail)
                .passwordHash(passwordEncoder.encode(request.password()))
                .accountStatus(AccountStatus.PENDING_VERIFICATION)
                .emailVerified(false)
                .roles(Set.of(studentRole))
                .build();

        User saved = userRepository.save(user);
        String otp = otpService.issueOtp(saved, false);
        EmailService.EmailDispatchResult dispatch = emailService.sendOtpEmail(
                saved.getEmail(), saved.getFullName(), otp, otpService.getOtpExpirationMinutes()
        );

        auditLogService.record(saved, "STUDENT_REGISTERED", "USER", saved.getId(), "Student registered pending OTP verification");

        String msg = dispatch.sent()
                ? "Registration successful. Verification OTP sent to your college email."
                : "Registration created. Verification OTP generated (SMTP not configured: " + dispatch.detail() + ").";
        return new RegistrationResult(msg, dispatch.sent(), dispatch.detail());
    }

    @Transactional(noRollbackFor = {BadRequestException.class, TooManyRequestsException.class})
    public String verifyOtp(VerifyOtpRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase(Locale.ROOT);
        User user = userRepository.findByEmailIgnoreCase(normalizedEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));

        if (user.isEmailVerified() && user.getAccountStatus() == AccountStatus.ACTIVE) {
            return "Account is already verified.";
        }

        otpService.verifyOtp(user, request.otp().trim());

        user.setEmailVerified(true);
        user.setAccountStatus(AccountStatus.ACTIVE);
        userRepository.save(user);

        auditLogService.record(user, "EMAIL_VERIFIED", "USER", user.getId(), "Student email verified via OTP");
        return "Account successfully verified. You can now log in.";
    }

    @Transactional
    public RegistrationResult resendOtp(ResendOtpRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase(Locale.ROOT);
        User user = userRepository.findByEmailIgnoreCase(normalizedEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));

        if (user.isEmailVerified() && user.getAccountStatus() == AccountStatus.ACTIVE) {
            throw new BadRequestException("Account is already verified");
        }

        String otp = otpService.issueOtp(user, true);
        EmailService.EmailDispatchResult dispatch = emailService.sendOtpEmail(
                user.getEmail(), user.getFullName(), otp, otpService.getOtpExpirationMinutes()
        );

        String msg = dispatch.sent()
                ? "A new verification OTP has been sent to your email."
                : "New OTP generated (SMTP not configured: " + dispatch.detail() + ").";
        return new RegistrationResult(msg, dispatch.sent(), dispatch.detail());
    }

    @Transactional
    public AuthSessionResult login(LoginRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase(Locale.ROOT);
        User user = userRepository.findByEmailIgnoreCase(normalizedEmail)
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new UnauthorizedException("Invalid email or password");
        }

        if (!user.isEmailVerified() || user.getAccountStatus() == AccountStatus.PENDING_VERIFICATION) {
            throw new ForbiddenException("Email verification required before logging in");
        }

        if (user.getAccountStatus() == AccountStatus.INVITED) {
            throw new ForbiddenException("Please accept your faculty invitation and set a password first");
        }

        if (user.getAccountStatus() != AccountStatus.ACTIVE) {
            throw new ForbiddenException("Account is suspended or inactive");
        }

        if (request.expectedRole() != null) {
            boolean hasRole = user.getRoles().stream()
                    .anyMatch(r -> r.getRoleName() == request.expectedRole());
            if (!hasRole) {
                throw new ForbiddenException("Account does not have the required " + request.expectedRole().name() + " role");
            }
        }

        user.setLastLoginAt(LocalDateTime.now());
        userRepository.save(user);

        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = refreshTokenService.createRefreshToken(user);

        auditLogService.record(user, "USER_LOGIN", "USER", user.getId(), "User authenticated successfully");

        AuthResponse authResponse = new AuthResponse(
                accessToken,
                "Bearer",
                jwtService.getAccessExpirationSeconds(),
                mapper.toUserSummary(user)
        );
        return new AuthSessionResult(authResponse, refreshToken);
    }

    @Transactional(noRollbackFor = UnauthorizedException.class)
    public AuthSessionResult refresh(String rawRefreshToken) {
        if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
            throw new UnauthorizedException("Refresh token missing");
        }

        RefreshTokenService.RotationResult rotated = refreshTokenService.rotateRefreshToken(rawRefreshToken);
        User user = rotated.user();
        String newAccessToken = jwtService.generateAccessToken(user);

        AuthResponse authResponse = new AuthResponse(
                newAccessToken,
                "Bearer",
                jwtService.getAccessExpirationSeconds(),
                mapper.toUserSummary(user)
        );
        return new AuthSessionResult(authResponse, rotated.newRawRefreshToken());
    }

    @Transactional
    public void logout(String rawRefreshToken) {
        refreshTokenService.revokeToken(rawRefreshToken);
    }

    @Transactional
    public String forgotPassword(ForgotPasswordRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase(Locale.ROOT);
        userRepository.findByEmailIgnoreCase(normalizedEmail).ifPresent(user -> {
            if (user.getAccountStatus() == AccountStatus.ACTIVE && user.isEmailVerified()) {
                String resetToken = otpService.issueSecureLinkToken(user, TokenPurpose.PASSWORD_RESET);
                String resetLink = frontendBaseUrl + "/reset-password?token=" + resetToken;
                emailService.sendPasswordResetEmail(
                        user.getEmail(), user.getFullName(), resetLink, otpService.getPasswordResetExpirationMinutes()
                );
                auditLogService.record(user, "PASSWORD_RESET_REQUESTED", "USER", user.getId(), "Password reset link issued");
            }
        });
        return "If an account with that email exists, password reset instructions have been sent.";
    }

    @Transactional
    public String resetPassword(ResetPasswordRequest request) {
        if (!request.newPassword().equals(request.confirmPassword())) {
            throw new BadRequestException("Password and confirm password do not match");
        }

        User user = otpService.consumeSecureLinkToken(request.token().trim(), TokenPurpose.PASSWORD_RESET);
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);

        refreshTokenService.revokeAllUserTokens(user.getId());
        auditLogService.record(user, "PASSWORD_RESET_COMPLETED", "USER", user.getId(), "Password updated and active sessions revoked");
        return "Password has been reset successfully. Please log in with your new password.";
    }

    @Transactional
    public String acceptFacultyInvite(AcceptInviteRequest request) {
        if (!request.password().equals(request.confirmPassword())) {
            throw new BadRequestException("Password and confirm password do not match");
        }

        User user = otpService.consumeSecureLinkToken(request.token().trim(), TokenPurpose.FACULTY_INVITE);
        boolean isFaculty = user.getRoles().stream().anyMatch(r -> r.getRoleName() == RoleName.FACULTY);
        if (!isFaculty) {
            throw new ForbiddenException("Invitation is not valid for this account");
        }

        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setEmailVerified(true);
        user.setAccountStatus(AccountStatus.ACTIVE);
        userRepository.save(user);

        auditLogService.record(user, "FACULTY_INVITE_ACCEPTED", "USER", user.getId(), "Faculty account activated");
        return "Faculty account activated successfully. You can now log in.";
    }

    private String extractDomain(String email) {
        int atIndex = email.lastIndexOf('@');
        if (atIndex < 0 || atIndex == email.length() - 1) {
            throw new BadRequestException("Invalid email address");
        }
        return email.substring(atIndex + 1).toLowerCase(Locale.ROOT);
    }
}
