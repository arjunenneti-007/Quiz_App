package com.quizmanagement.controller;

import com.quizmanagement.dto.common.ApiResponse;
import com.quizmanagement.dto.common.PagedResponse;
import com.quizmanagement.dto.user.ChangePasswordRequest;
import com.quizmanagement.dto.user.UpdateProfileRequest;
import com.quizmanagement.dto.user.UserProfileDto;
import com.quizmanagement.enums.RoleName;
import com.quizmanagement.security.CustomUserDetails;
import com.quizmanagement.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/users/me")
    public ApiResponse<UserProfileDto> getCurrentUser(@AuthenticationPrincipal CustomUserDetails currentUser) {
        return ApiResponse.ok("Profile fetched", userService.getCurrentUserProfile(currentUser.getId()));
    }

    @PutMapping("/users/me")
    public ApiResponse<UserProfileDto> updateCurrentUser(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @Valid @RequestBody UpdateProfileRequest request
    ) {
        return ApiResponse.ok("Profile updated", userService.updateCurrentUserProfile(currentUser.getId(), request));
    }

    @PutMapping("/users/me/password")
    public ApiResponse<Void> changePassword(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @Valid @RequestBody ChangePasswordRequest request
    ) {
        return ApiResponse.ok(userService.changePassword(currentUser.getId(), request));
    }

    @GetMapping("/students")
    @PreAuthorize("hasAnyRole('FACULTY', 'SUPER_ADMIN')")
    public ApiResponse<PagedResponse<UserProfileDto>> listStudents(@PageableDefault(size = 20) Pageable pageable) {
        return ApiResponse.ok("Students fetched", userService.listUsersByRole(RoleName.STUDENT, pageable));
    }

    @GetMapping("/faculty")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ApiResponse<PagedResponse<UserProfileDto>> listFaculty(@PageableDefault(size = 20) Pageable pageable) {
        return ApiResponse.ok("Faculty fetched", userService.listUsersByRole(RoleName.FACULTY, pageable));
    }
}
