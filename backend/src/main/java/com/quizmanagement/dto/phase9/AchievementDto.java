package com.quizmanagement.dto.phase9;

import java.time.LocalDateTime;

public record AchievementDto(
        Long id,
        String code,
        String title,
        String description,
        LocalDateTime earnedAt
) {
}
