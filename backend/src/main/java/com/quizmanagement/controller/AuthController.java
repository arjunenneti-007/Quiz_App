package com.quizmanagement.controller;

import com.quizmanagement.dto.auth.*;
import com.quizmanagement.dto.common.ApiResponse;
import com.quizmanagement.security.CookieUtils;
import com.quizmanagement.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final CookieUtils cookieUtils;

    @PostMapping("/register/student")
    public ResponseEntity<ApiResponse<Map<String, Object>>> registerStudent(
            @Valid @RequestBody StudentRegisterRequest request
    ) {
        AuthService.RegistrationResult result = authService.registerStudent(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(
                result.message(),
                Map.of(
                        "emailDispatched", result.emailDispatched(),
                        "emailDetail", result.emailDetail()
                )
        ));
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<ApiResponse<Void>> verifyOtp(@Valid @RequestBody VerifyOtpRequest request) {
        String message = authService.verifyOtp(request);
        return ResponseEntity.ok(ApiResponse.ok(message));
    }

    @PostMapping("/resend-otp")
    public ResponseEntity<ApiResponse<Map<String, Object>>> resendOtp(@Valid @RequestBody ResendOtpRequest request) {
        AuthService.RegistrationResult result = authService.resendOtp(request);
        return ResponseEntity.ok(ApiResponse.ok(
                result.message(),
                Map.of(
                        "emailDispatched", result.emailDispatched(),
                        "emailDetail", result.emailDetail()
                )
        ));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        AuthService.AuthSessionResult session = authService.login(request);
        ResponseCookie cookie = cookieUtils.createRefreshCookie(session.rawRefreshToken());
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(ApiResponse.ok("Login successful", session.authResponse()));
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthResponse>> refresh(HttpServletRequest request) {
        String rawRefreshToken = cookieUtils.extractRefreshToken(request).orElse(null);
        AuthService.AuthSessionResult session = authService.refresh(rawRefreshToken);
        ResponseCookie cookie = cookieUtils.createRefreshCookie(session.rawRefreshToken());
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(ApiResponse.ok("Token refreshed", session.authResponse()));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(HttpServletRequest request) {
        cookieUtils.extractRefreshToken(request).ifPresent(authService::logout);
        ResponseCookie cleared = cookieUtils.clearRefreshCookie();
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cleared.toString())
                .body(ApiResponse.ok("Logged out successfully"));
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<ApiResponse<Void>> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        String message = authService.forgotPassword(request);
        return ResponseEntity.ok(ApiResponse.ok(message));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse<Void>> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        String message = authService.resetPassword(request);
        ResponseCookie cleared = cookieUtils.clearRefreshCookie();
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cleared.toString())
                .body(ApiResponse.ok(message));
    }

    @PostMapping("/accept-invite")
    public ResponseEntity<ApiResponse<Void>> acceptInvite(@Valid @RequestBody AcceptInviteRequest request) {
        String message = authService.acceptFacultyInvite(request);
        return ResponseEntity.ok(ApiResponse.ok(message));
    }
}
