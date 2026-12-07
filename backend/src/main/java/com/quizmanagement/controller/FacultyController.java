package com.quizmanagement.controller;

import com.quizmanagement.dto.attempt.AttemptSummaryDto;
import com.quizmanagement.dto.attempt.ResultDto;
import com.quizmanagement.dto.common.ApiResponse;
import com.quizmanagement.dto.common.PagedResponse;
import com.quizmanagement.dto.faculty.*;
import com.quizmanagement.enums.AttemptStatus;
import com.quizmanagement.security.CustomUserDetails;
import com.quizmanagement.service.FacultyDashboardService;
import com.quizmanagement.service.ManualGradingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/faculty")
@PreAuthorize("hasAnyRole('FACULTY', 'SUPER_ADMIN')")
@RequiredArgsConstructor
public class FacultyController {

    private final FacultyDashboardService facultyDashboardService;
    private final ManualGradingService manualGradingService;

    @GetMapping("/dashboard")
    public ApiResponse<FacultyDashboardDto> getDashboard(@AuthenticationPrincipal CustomUserDetails currentUser) {
        return ApiResponse.ok("Faculty dashboard fetched", facultyDashboardService.getDashboard(currentUser));
    }

    @GetMapping("/monitoring")
    public ApiResponse<List<FacultyQuizMonitoringDto>> getMonitoring(@AuthenticationPrincipal CustomUserDetails currentUser) {
        return ApiResponse.ok("Quiz monitoring fetched", facultyDashboardService.getMonitoring(currentUser));
    }

    @GetMapping("/attempts")
    public ApiResponse<PagedResponse<AttemptSummaryDto>> listAttempts(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @RequestParam(required = false) Long quizId,
            @RequestParam(required = false) AttemptStatus status,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return ApiResponse.ok("Attempts fetched", facultyDashboardService.listAttempts(currentUser, quizId, status, pageable));
    }

    @GetMapping("/analytics")
    public ApiResponse<FacultyAnalyticsDto> getAnalytics(@AuthenticationPrincipal CustomUserDetails currentUser) {
        return ApiResponse.ok("Faculty analytics fetched", facultyDashboardService.getAnalytics(currentUser));
    }

    @GetMapping("/grading/pending")
    public ApiResponse<List<PendingGradingItemDto>> listPendingGrading(@AuthenticationPrincipal CustomUserDetails currentUser) {
        return ApiResponse.ok("Pending manual grading items fetched", manualGradingService.listPendingForFaculty(currentUser));
    }

    @PostMapping("/grading/answers/{answerId}")
    public ApiResponse<ResultDto> gradeAnswer(
            @PathVariable Long answerId,
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @Valid @RequestBody ManualGradeRequest request
    ) {
        return ApiResponse.ok("Answer graded", manualGradingService.gradeAnswer(answerId, request, currentUser));
    }

    @GetMapping(value = "/quizzes/{quizId}/results/export", produces = "text/csv")
    public ResponseEntity<String> exportResultsCsv(
            @PathVariable Long quizId,
            @AuthenticationPrincipal CustomUserDetails currentUser
    ) {
        String csv = facultyDashboardService.exportQuizResultsCsv(quizId, currentUser);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=quiz-" + quizId + "-results.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csv);
    }
}
