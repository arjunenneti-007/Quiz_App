package com.quizmanagement.controller;

import com.quizmanagement.dto.common.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/health")
@RequiredArgsConstructor
public class HealthController {

    private final Environment environment;

    @Value("${spring.application.name:quiz-management-backend}")
    private String applicationName;

    @GetMapping
    public ApiResponse<Map<String, Object>> health() {
        String[] profiles = environment.getActiveProfiles();
        String activeProfile = profiles.length > 0 ? String.join(",", profiles) : "default";
        return ApiResponse.ok("QuizPro backend is running", Map.of(
                "service", applicationName,
                "status", "UP",
                "profile", activeProfile
        ));
    }
}
