package com.quizmanagement.dto.admin;

import java.time.Instant;

public record CollegeEmailDomainResponse(
        Long id,
        String domain,
        String collegeName,
        boolean active,
        Instant createdAt,
        Instant updatedAt
) {
}
