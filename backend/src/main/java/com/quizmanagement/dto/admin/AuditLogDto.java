package com.quizmanagement.dto.admin;

import java.time.Instant;

public record AuditLogDto(
        Long id,
        Long actorUserId,
        String actorEmail,
        String action,
        String entityType,
        Long entityId,
        String details,
        String ipAddress,
        Instant createdAt
) {
}
