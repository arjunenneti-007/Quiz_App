package com.quizmanagement.dto.phase9;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CertificateDto(
        Long id,
        String certificateUid,
        Long studentId,
        String studentName,
        Long quizId,
        String quizTitle,
        String institutionName,
        BigDecimal percentage,
        LocalDateTime issuedAt,
        boolean revoked,
        String revocationReason
) {
}
