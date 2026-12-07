package com.quizmanagement.dto.admin;

import java.time.Instant;

public record AdminNotificationDto(
        Long id,
        String category,
        String title,
        String message,
        String actorEmail,
        Instant createdAt
) {
}
