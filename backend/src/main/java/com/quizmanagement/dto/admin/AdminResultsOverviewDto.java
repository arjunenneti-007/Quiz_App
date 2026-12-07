package com.quizmanagement.dto.admin;

import com.quizmanagement.dto.attempt.ResultDto;
import com.quizmanagement.dto.common.PagedResponse;

import java.math.BigDecimal;

public record AdminResultsOverviewDto(
        long totalEvaluatedAttempts,
        BigDecimal averagePercentage,
        BigDecimal passPercentage,
        BigDecimal failPercentage,
        PagedResponse<ResultDto> results
) {
}
