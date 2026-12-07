package com.quizmanagement.controller;

import com.quizmanagement.dto.attempt.ResultDto;
import com.quizmanagement.dto.common.ApiResponse;
import com.quizmanagement.dto.common.PagedResponse;
import com.quizmanagement.security.CustomUserDetails;
import com.quizmanagement.service.ResultService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/results")
@RequiredArgsConstructor
public class ResultController {

    private final ResultService resultService;

    @GetMapping("/{attemptId}")
    public ApiResponse<ResultDto> getResultByAttempt(
            @PathVariable Long attemptId,
            @AuthenticationPrincipal CustomUserDetails currentUser
    ) {
        return ApiResponse.ok("Result fetched", resultService.getResultByAttemptId(attemptId, currentUser));
    }

    @GetMapping
    public ApiResponse<PagedResponse<ResultDto>> listResults(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return ApiResponse.ok("Results fetched", resultService.listResults(currentUser, pageable));
    }
}
