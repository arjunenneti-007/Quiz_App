package com.quizmanagement.dto.phase9;

import java.math.BigDecimal;

public record LeaderboardEntryDto(
        int rank,
        Long studentId,
        String displayName,
        BigDecimal obtainedMarks,
        int totalMarks,
        BigDecimal percentage,
        int timeTakenSeconds
) {
}
