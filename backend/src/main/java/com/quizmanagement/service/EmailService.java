package com.quizmanagement.service;

public interface EmailService {

    record EmailDispatchResult(boolean sent, String detail) {
    }

    EmailDispatchResult sendOtpEmail(String toEmail, String fullName, String otpCode, int expiryMinutes);

    EmailDispatchResult sendFacultyInvitationEmail(String toEmail, String fullName, String inviteLink, int expiryHours);

    EmailDispatchResult sendPasswordResetEmail(String toEmail, String fullName, String resetLink, int expiryMinutes);
}
