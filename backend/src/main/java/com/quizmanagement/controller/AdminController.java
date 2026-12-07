package com.quizmanagement.controller;

import com.quizmanagement.dto.admin.*;
import com.quizmanagement.dto.attempt.AttemptSummaryDto;
import com.quizmanagement.dto.common.ApiResponse;
import com.quizmanagement.dto.common.PagedResponse;
import com.quizmanagement.dto.quiz.QuizSummaryDto;
import com.quizmanagement.dto.user.UserProfileDto;
import com.quizmanagement.enums.AccountStatus;
import com.quizmanagement.enums.QuizStatus;
import com.quizmanagement.enums.RoleName;
import com.quizmanagement.security.CustomUserDetails;
import com.quizmanagement.service.AdminService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin")
@PreAuthorize("hasRole('SUPER_ADMIN')")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/dashboard")
    public ApiResponse<AdminDashboardDto> getDashboard() {
        return ApiResponse.ok("Admin dashboard fetched", adminService.getDashboard());
    }

    @GetMapping("/users")
    public ApiResponse<PagedResponse<UserProfileDto>> listUsers(
            @RequestParam(required = false) RoleName role,
            @RequestParam(required = false) AccountStatus status,
            @RequestParam(required = false) String search,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return ApiResponse.ok("Users fetched", adminService.listUsers(role, status, search, pageable));
    }

    @GetMapping("/users/{id}")
    public ApiResponse<UserProfileDto> getUser(@PathVariable Long id) {
        return ApiResponse.ok("User fetched", adminService.getUserById(id));
    }

    @PutMapping("/users/{id}/status")
    public ApiResponse<UserProfileDto> updateUserStatus(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserStatusRequest request
    ) {
        return ApiResponse.ok("User status updated", adminService.updateUserStatus(currentUser.getId(), id, request));
    }

    @GetMapping(value = "/students/export", produces = "text/csv")
    public ResponseEntity<String> exportStudentsCsv() {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=students-export.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(adminService.exportStudentsCsv());
    }

    @PostMapping("/faculty/invite")
    public ResponseEntity<ApiResponse<UserProfileDto>> inviteFaculty(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @Valid @RequestBody FacultyInviteRequest request
    ) {
        UserProfileDto invited = adminService.inviteFaculty(currentUser.getId(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Faculty invitation created", invited));
    }

    @PutMapping("/faculty/{id}/department")
    public ApiResponse<UserProfileDto> updateFacultyDepartment(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @PathVariable Long id,
            @Valid @RequestBody UpdateFacultyDepartmentRequest request
    ) {
        return ApiResponse.ok("Faculty department updated",
                adminService.updateFacultyDepartment(currentUser.getId(), id, request));
    }

    @GetMapping("/email-domains")
    public ApiResponse<PagedResponse<CollegeEmailDomainResponse>> listDomains(
            @RequestParam(required = false) Boolean active,
            @RequestParam(required = false) String search,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return ApiResponse.ok("College email domains fetched", adminService.listEmailDomains(active, search, pageable));
    }

    @PostMapping("/email-domains")
    public ResponseEntity<ApiResponse<CollegeEmailDomainResponse>> createDomain(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @Valid @RequestBody CollegeEmailDomainRequest request
    ) {
        CollegeEmailDomainResponse created = adminService.createEmailDomain(currentUser.getId(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("College email domain added", created));
    }

    @PutMapping("/email-domains/{id}")
    public ApiResponse<CollegeEmailDomainResponse> updateDomain(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @PathVariable Long id,
            @Valid @RequestBody CollegeEmailDomainRequest request
    ) {
        return ApiResponse.ok("College email domain updated",
                adminService.updateEmailDomain(currentUser.getId(), id, request));
    }

    @DeleteMapping("/email-domains/{id}")
    public ApiResponse<Void> deleteDomain(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @PathVariable Long id
    ) {
        adminService.deleteEmailDomain(currentUser.getId(), id);
        return ApiResponse.ok("College email domain deleted");
    }

    @GetMapping("/quizzes")
    public ApiResponse<PagedResponse<QuizSummaryDto>> listQuizzes(
            @RequestParam(required = false) QuizStatus status,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return ApiResponse.ok("Platform quizzes fetched", adminService.listAllQuizzes(status, pageable));
    }

    @PostMapping("/quizzes/{id}/archive")
    public ApiResponse<QuizSummaryDto> archiveQuiz(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @PathVariable Long id
    ) {
        return ApiResponse.ok("Quiz archived", adminService.archiveQuizAsAdmin(currentUser.getId(), id));
    }

    @GetMapping("/attempts")
    public ApiResponse<PagedResponse<AttemptSummaryDto>> listAttempts(@PageableDefault(size = 20) Pageable pageable) {
        return ApiResponse.ok("Platform attempts fetched", adminService.listAllAttempts(pageable));
    }

    @GetMapping("/results")
    public ApiResponse<AdminResultsOverviewDto> getResultsOverview(@PageableDefault(size = 20) Pageable pageable) {
        return ApiResponse.ok("Results overview fetched", adminService.getResultsOverview(pageable));
    }

    @GetMapping("/analytics")
    public ApiResponse<AdminAnalyticsDto> getPlatformAnalytics() {
        return ApiResponse.ok("Platform analytics fetched", adminService.getPlatformAnalytics());
    }

    @GetMapping(value = "/analytics/export", produces = "text/csv")
    public ResponseEntity<String> exportPlatformResultsCsv() {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=platform-results.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(adminService.exportPlatformResultsCsv());
    }

    @GetMapping("/audit-logs")
    public ApiResponse<PagedResponse<AuditLogDto>> listAuditLogs(@PageableDefault(size = 20) Pageable pageable) {
        return ApiResponse.ok("Audit logs fetched", adminService.listAuditLogs(pageable));
    }

    @GetMapping("/notifications")
    public ApiResponse<List<AdminNotificationDto>> listNotifications() {
        return ApiResponse.ok("Notifications fetched", adminService.listNotifications());
    }

    @GetMapping("/settings")
    public ApiResponse<SystemSettingsDto> getSystemSettings() {
        return ApiResponse.ok("System settings fetched", adminService.getSystemSettings());
    }

    @PutMapping("/settings")
    public ApiResponse<SystemSettingsDto> updateSystemSettings(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @Valid @RequestBody UpdateSystemSettingsRequest request
    ) {
        return ApiResponse.ok("System settings updated", adminService.updateSystemSettings(currentUser.getId(), request));
    }
}
