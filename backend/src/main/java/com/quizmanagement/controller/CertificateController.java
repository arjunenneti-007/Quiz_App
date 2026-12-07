package com.quizmanagement.controller;

import com.quizmanagement.dto.common.ApiResponse;
import com.quizmanagement.dto.phase9.CertificateDto;
import com.quizmanagement.dto.phase9.CertificateTemplateDto;
import com.quizmanagement.dto.phase9.PublicCertificateVerifyDto;
import com.quizmanagement.security.CustomUserDetails;
import com.quizmanagement.service.CertificateService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class CertificateController {

    private final CertificateService certificateService;

    @PostMapping("/certificates/issue/{attemptId}")
    public ApiResponse<CertificateDto> issueForAttempt(
            @PathVariable Long attemptId,
            @AuthenticationPrincipal CustomUserDetails currentUser
    ) {
        return ApiResponse.ok("Certificate issued", certificateService.issueForAttempt(attemptId, currentUser));
    }

    @GetMapping("/certificates/my")
    @PreAuthorize("hasRole('STUDENT')")
    public ApiResponse<List<CertificateDto>> myCertificates(@AuthenticationPrincipal CustomUserDetails currentUser) {
        return ApiResponse.ok("Certificates fetched", certificateService.listMyCertificates(currentUser.getId()));
    }

    @GetMapping("/certificates/verify/{uid}")
    public ApiResponse<PublicCertificateVerifyDto> verifyPublic(@PathVariable String uid) {
        return ApiResponse.ok("Certificate verified", certificateService.verifyPublic(uid));
    }

    @GetMapping(value = "/certificates/{uid}/qr", produces = MediaType.IMAGE_PNG_VALUE)
    public ResponseEntity<byte[]> qrPng(@PathVariable String uid) {
        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_PNG)
                .body(certificateService.generateQrPng(uid));
    }

    @PostMapping("/admin/certificates/{id}/revoke")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ApiResponse<CertificateDto> revoke(
            @PathVariable Long id,
            @RequestBody(required = false) Map<String, String> body,
            @AuthenticationPrincipal CustomUserDetails currentUser
    ) {
        String reason = body != null ? body.get("reason") : null;
        return ApiResponse.ok("Certificate revoked", certificateService.revokeCertificate(id, reason, currentUser));
    }

    @GetMapping("/admin/certificate-templates")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ApiResponse<List<CertificateTemplateDto>> listTemplates() {
        return ApiResponse.ok("Templates fetched", certificateService.listTemplates());
    }

    @PostMapping("/admin/certificate-templates")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ApiResponse<CertificateTemplateDto> createTemplate(
            @Valid @RequestBody CertificateTemplateDto dto,
            @AuthenticationPrincipal CustomUserDetails currentUser
    ) {
        return ApiResponse.ok("Template created", certificateService.createTemplate(dto, currentUser));
    }
}
