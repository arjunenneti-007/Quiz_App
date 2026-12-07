package com.quizmanagement.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.quizmanagement.dto.phase9.CertificateDto;
import com.quizmanagement.dto.phase9.CertificateTemplateDto;
import com.quizmanagement.dto.phase9.PublicCertificateVerifyDto;
import com.quizmanagement.entity.*;
import com.quizmanagement.enums.EvaluationStatus;
import com.quizmanagement.enums.RoleName;
import com.quizmanagement.exception.BadRequestException;
import com.quizmanagement.exception.ForbiddenException;
import com.quizmanagement.exception.ResourceNotFoundException;
import com.quizmanagement.mapper.EntityMapper;
import com.quizmanagement.repository.*;
import com.quizmanagement.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CertificateService {

    private final CertificateRepository certificateRepository;
    private final CertificateTemplateRepository templateRepository;
    private final ResultRepository resultRepository;
    private final UserRepository userRepository;
    private final AuditLogService auditLogService;
    private final EntityMapper mapper;

    @Value("${app.frontend-base-url:http://localhost:5173}")
    private String frontendBaseUrl;

    @Transactional
    public CertificateDto issueForAttempt(Long attemptId, CustomUserDetails currentUser) {
        Result result = resultRepository.findByAttemptId(attemptId)
                .orElseThrow(() -> new ResourceNotFoundException("Result not found for attempt " + attemptId));

        QuizAttempt attempt = result.getAttempt();
        Quiz quiz = attempt.getQuiz();

        boolean isAdmin = currentUser.getRoleNames().contains(RoleName.SUPER_ADMIN);
        boolean isQuizFaculty = currentUser.getRoleNames().contains(RoleName.FACULTY)
                && quiz.getFaculty().getId().equals(currentUser.getId());
        boolean isStudentOwner = attempt.getStudent().getId().equals(currentUser.getId());

        if (!isAdmin && !isQuizFaculty && !isStudentOwner) {
            throw new ForbiddenException("You do not have permission to issue a certificate for this attempt");
        }
        if (!quiz.isCertificateEnabled()) {
            throw new BadRequestException("Certificates are not enabled for this quiz");
        }
        if (result.getEvaluationStatus() != EvaluationStatus.FINAL) {
            throw new BadRequestException("Cannot issue certificate while evaluation is pending");
        }
        if (result.getPercentage().compareTo(quiz.getCertificateMinPercentage()) < 0) {
            throw new BadRequestException("Minimum percentage (" + quiz.getCertificateMinPercentage() + "%) not met for certificate");
        }

        return certificateRepository.findByAttemptId(attemptId)
                .map(mapper::toCertificateDto)
                .orElseGet(() -> {
                    CertificateTemplate template = templateRepository.findFirstByActiveTrueOrderByIdAsc()
                            .orElseGet(() -> templateRepository.save(CertificateTemplate.builder()
                                    .name("Default Academic Certificate")
                                    .institutionName("QuizPro Institutional Assessment")
                                    .signatureTitle("Controller of Examinations")
                                    .accentColor("#4f46e5")
                                    .active(true)
                                    .build()));

                    User issuer = userRepository.findById(currentUser.getId()).orElse(null);
                    String uid = "QP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

                    Certificate cert = Certificate.builder()
                            .certificateUid(uid)
                            .student(attempt.getStudent())
                            .quiz(quiz)
                            .attempt(attempt)
                            .template(template)
                            .studentName(attempt.getStudent().getFullName())
                            .quizTitle(quiz.getTitle())
                            .institutionName(template.getInstitutionName())
                            .percentage(result.getPercentage())
                            .issuedAt(LocalDateTime.now())
                            .revoked(false)
                            .issuedBy(issuer)
                            .build();

                    Certificate saved = certificateRepository.save(cert);
                    auditLogService.record(issuer, "CERTIFICATE_ISSUED", "CERTIFICATE", saved.getId(),
                            "Issued certificate " + saved.getCertificateUid() + " for attempt " + attemptId);
                    return mapper.toCertificateDto(saved);
                });
    }

    @Transactional(readOnly = true)
    public List<CertificateDto> listMyCertificates(Long studentId) {
        return certificateRepository.findByStudentIdOrderByIssuedAtDesc(studentId).stream()
                .map(mapper::toCertificateDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public PublicCertificateVerifyDto verifyPublic(String uid) {
        Certificate cert = certificateRepository.findByCertificateUid(uid.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Certificate not found"));

        return new PublicCertificateVerifyDto(
                cert.getCertificateUid(),
                !cert.isRevoked(),
                cert.getStudentName(),
                cert.getQuizTitle(),
                cert.getInstitutionName(),
                cert.getPercentage(),
                cert.getIssuedAt(),
                cert.isRevoked(),
                cert.getRevocationReason()
        );
    }

    public byte[] generateQrPng(String uid) {
        certificateRepository.findByCertificateUid(uid.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Certificate not found"));
        try {
            String verifyUrl = frontendBaseUrl + "/verify-certificate/" + uid.trim();
            QRCodeWriter writer = new QRCodeWriter();
            BitMatrix matrix = writer.encode(verifyUrl, BarcodeFormat.QR_CODE, 240, 240);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(matrix, "PNG", out);
            return out.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("Failed to generate QR code", e);
        }
    }

    @Transactional
    public CertificateDto revokeCertificate(Long certificateId, String reason, CustomUserDetails currentUser) {
        Certificate cert = certificateRepository.findById(certificateId)
                .orElseThrow(() -> new ResourceNotFoundException("Certificate not found"));
        User actor = userRepository.findById(currentUser.getId()).orElse(null);

        cert.setRevoked(true);
        cert.setRevokedAt(LocalDateTime.now());
        cert.setRevocationReason(reason != null && !reason.isBlank() ? reason.trim() : "Revoked by administrator");
        Certificate saved = certificateRepository.save(cert);

        auditLogService.record(actor, "CERTIFICATE_REVOKED", "CERTIFICATE", saved.getId(),
                "Revoked certificate " + saved.getCertificateUid() + ": " + saved.getRevocationReason());
        return mapper.toCertificateDto(saved);
    }

    @Transactional(readOnly = true)
    public List<CertificateTemplateDto> listTemplates() {
        return templateRepository.findAll().stream().map(mapper::toCertificateTemplateDto).toList();
    }

    @Transactional
    public CertificateTemplateDto createTemplate(CertificateTemplateDto dto, CustomUserDetails currentUser) {
        User actor = userRepository.findById(currentUser.getId()).orElse(null);
        CertificateTemplate saved = templateRepository.save(CertificateTemplate.builder()
                .name(dto.name().trim())
                .institutionName(dto.institutionName().trim())
                .signatureTitle(dto.signatureTitle().trim())
                .accentColor(dto.accentColor() != null && !dto.accentColor().isBlank() ? dto.accentColor() : "#4f46e5")
                .active(dto.active())
                .build());
        auditLogService.record(actor, "CERTIFICATE_TEMPLATE_CREATED", "CERTIFICATE_TEMPLATE", saved.getId(),
                "Created template " + saved.getName());
        return mapper.toCertificateTemplateDto(saved);
    }
}
