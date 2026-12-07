package com.quizmanagement.controller;

import com.quizmanagement.dto.attempt.*;
import com.quizmanagement.dto.common.ApiResponse;
import com.quizmanagement.dto.common.PagedResponse;
import com.quizmanagement.security.CustomUserDetails;
import com.quizmanagement.service.AttemptService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class AttemptController {

    private final AttemptService attemptService;

    @PostMapping("/quizzes/{quizId}/attempts")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ApiResponse<AttemptDto>> startAttempt(
            @PathVariable Long quizId,
            @AuthenticationPrincipal CustomUserDetails currentUser
    ) {
        AttemptDto started = attemptService.startOrResumeAttempt(quizId, currentUser);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Attempt ready", started));
    }

    @GetMapping("/attempts/me")
    @PreAuthorize("hasRole('STUDENT')")
    public ApiResponse<PagedResponse<AttemptSummaryDto>> listMyAttempts(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return ApiResponse.ok("Attempts fetched", attemptService.listMyAttempts(currentUser, pageable));
    }

    @GetMapping("/attempts/{id}")
    public ApiResponse<AttemptDto> getAttempt(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails currentUser
    ) {
        return ApiResponse.ok("Attempt fetched", attemptService.getAttempt(id, currentUser));
    }

    @PutMapping("/attempts/{id}/answers")
    @PreAuthorize("hasRole('STUDENT')")
    public ApiResponse<SavedAnswerDto> saveAnswer(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @Valid @RequestBody SubmitAnswerRequest request
    ) {
        return ApiResponse.ok("Answer saved", attemptService.saveAnswer(id, request, currentUser));
    }

    @PostMapping("/attempts/{id}/submit")
    @PreAuthorize("hasRole('STUDENT')")
    public ApiResponse<ResultDto> submitAttempt(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @Valid @RequestBody(required = false) SubmitAttemptRequest request
    ) {
        return ApiResponse.ok("Attempt submitted", attemptService.submitAttempt(id, request, currentUser));
    }
}
