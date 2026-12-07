package com.quizmanagement.controller;

import com.quizmanagement.dto.common.ApiResponse;
import com.quizmanagement.dto.student.StudentAnalyticsDto;
import com.quizmanagement.dto.student.StudentDashboardDto;
import com.quizmanagement.security.CustomUserDetails;
import com.quizmanagement.service.StudentDashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/student")
@PreAuthorize("hasRole('STUDENT')")
@RequiredArgsConstructor
public class StudentController {

    private final StudentDashboardService studentDashboardService;

    @GetMapping("/dashboard")
    public ApiResponse<StudentDashboardDto> getDashboard(@AuthenticationPrincipal CustomUserDetails currentUser) {
        return ApiResponse.ok("Student dashboard fetched", studentDashboardService.getDashboard(currentUser));
    }

    @GetMapping("/analytics")
    public ApiResponse<StudentAnalyticsDto> getAnalytics(@AuthenticationPrincipal CustomUserDetails currentUser) {
        return ApiResponse.ok("Student analytics fetched", studentDashboardService.getAnalytics(currentUser));
    }
}
