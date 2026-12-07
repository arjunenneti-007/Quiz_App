package com.quizmanagement.dto.admin;

import com.quizmanagement.enums.AccountStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateUserStatusRequest(
        @NotNull(message = "Account status is required")
        AccountStatus accountStatus
) {
}
