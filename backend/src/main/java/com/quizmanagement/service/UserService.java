package com.quizmanagement.service;

import com.quizmanagement.dto.common.PagedResponse;
import com.quizmanagement.dto.user.ChangePasswordRequest;
import com.quizmanagement.dto.user.UpdateProfileRequest;
import com.quizmanagement.dto.user.UserProfileDto;
import com.quizmanagement.entity.User;
import com.quizmanagement.enums.RoleName;
import com.quizmanagement.exception.BadRequestException;
import com.quizmanagement.exception.ResourceNotFoundException;
import com.quizmanagement.mapper.EntityMapper;
import com.quizmanagement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenService refreshTokenService;
    private final AuditLogService auditLogService;
    private final EntityMapper mapper;

    @Transactional(readOnly = true)
    public UserProfileDto getCurrentUserProfile(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return mapper.toUserProfile(user);
    }

    @Transactional
    public UserProfileDto updateCurrentUserProfile(Long userId, UpdateProfileRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setFullName(request.fullName().trim());
        if (request.themePreference() != null) {
            user.setThemePreference(request.themePreference());
        }
        if (request.accentColor() != null) {
            user.setAccentColor(request.accentColor());
        }
        if (request.department() != null) {
            user.setDepartment(request.department().trim());
        }
        return mapper.toUserProfile(userRepository.save(user));
    }

    @Transactional
    public String changePassword(Long userId, ChangePasswordRequest request) {
        if (!request.newPassword().equals(request.confirmPassword())) {
            throw new BadRequestException("New password and confirm password do not match");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw new BadRequestException("Current password is incorrect");
        }

        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
        refreshTokenService.revokeAllUserTokens(user.getId());
        auditLogService.record(user, "PASSWORD_CHANGED", "USER", user.getId(), "User changed password");
        return "Password changed successfully.";
    }

    @Transactional(readOnly = true)
    public PagedResponse<UserProfileDto> listUsersByRole(RoleName roleName, Pageable pageable) {
        Page<UserProfileDto> page = userRepository.findAllByRole(roleName, pageable)
                .map(mapper::toUserProfile);
        return PagedResponse.from(page);
    }
}
