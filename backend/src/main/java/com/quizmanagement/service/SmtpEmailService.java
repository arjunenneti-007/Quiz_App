package com.quizmanagement.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class SmtpEmailService implements EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:}")
    private String mailUsername;

    @Value("${spring.mail.password:}")
    private String mailPassword;

    @Value("${MAIL_FROM:noreply@quizpro.edu}")
    private String mailFrom;

    @Override
    public EmailDispatchResult sendOtpEmail(String toEmail, String fullName, String otpCode, int expiryMinutes) {
        String subject = "QuizPro — Verify Your College Email";
        String body = """
                Hello %s,

                Your QuizPro verification code is: %s

                This code expires in %d minutes. If you did not register for QuizPro, please ignore this email.
                """.formatted(fullName, otpCode, expiryMinutes);
        return sendEmail(toEmail, subject, body);
    }

    @Override
    public EmailDispatchResult sendFacultyInvitationEmail(String toEmail, String fullName, String inviteLink, int expiryHours) {
        String subject = "QuizPro — Faculty Account Invitation";
        String body = """
                Hello %s,

                You have been invited to join QuizPro as a Faculty member.
                Set your password using the link below (valid for %d hours):

                %s
                """.formatted(fullName, expiryHours, inviteLink);
        return sendEmail(toEmail, subject, body);
    }

    @Override
    public EmailDispatchResult sendPasswordResetEmail(String toEmail, String fullName, String resetLink, int expiryMinutes) {
        String subject = "QuizPro — Password Reset Request";
        String body = """
                Hello %s,

                We received a request to reset your QuizPro password.
                Use the link below to set a new password (valid for %d minutes):

                %s

                If you did not request this, you can safely ignore this email.
                """.formatted(fullName, expiryMinutes, resetLink);
        return sendEmail(toEmail, subject, body);
    }

    private EmailDispatchResult sendEmail(String toEmail, String subject, String body) {
        if (mailUsername == null || mailUsername.isBlank() || mailPassword == null || mailPassword.isBlank()) {
            log.warn("SMTP credentials are not configured (MAIL_USERNAME / MAIL_PASSWORD missing). Email to {} was NOT sent.", toEmail);
            return new EmailDispatchResult(false, "SMTP credentials not configured");
        }
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(mailFrom);
            message.setTo(toEmail);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
            return new EmailDispatchResult(true, "Email dispatched via SMTP");
        } catch (Exception ex) {
            log.error("Failed to send email to {}: {}", toEmail, ex.getMessage());
            return new EmailDispatchResult(false, "SMTP send failed: " + ex.getMessage());
        }
    }
}
