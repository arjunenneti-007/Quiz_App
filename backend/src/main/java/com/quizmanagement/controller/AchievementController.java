package com.quizmanagement.controller;

import com.quizmanagement.dto.common.ApiResponse;
import com.quizmanagement.dto.phase9.AchievementDto;
import com.quizmanagement.security.CustomUserDetails;
import com.quizmanagement.service.AchievementService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/student/achievements")
@PreAuthorize("hasRole('STUDENT')")
@RequiredArgsConstructor
public class AchievementController {

    private final AchievementService achievementService;

    @GetMapping
    public ApiResponse<List<AchievementDto>> myAchievements(@AuthenticationPrincipal CustomUserDetails currentUser) {
        return ApiResponse.ok("Achievements fetched", achievementService.listForStudent(currentUser.getId()));
    }
}
