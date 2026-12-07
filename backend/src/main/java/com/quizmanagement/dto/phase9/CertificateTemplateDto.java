package com.quizmanagement.dto.phase9;

import jakarta.validation.constraints.NotBlank;

public record CertificateTemplateDto(
        Long id,
        @NotBlank String name,
        @NotBlank String institutionName,
        @NotBlank String signatureTitle,
        String accentColor,
        boolean active
) {
}
