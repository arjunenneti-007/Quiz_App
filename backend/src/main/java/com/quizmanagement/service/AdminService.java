package com.quizmanagement.service;

import com.quizmanagement.dto.admin.*;
import com.quizmanagement.dto.attempt.AttemptSummaryDto;
import com.quizmanagement.dto.attempt.ResultDto;
import com.quizmanagement.dto.common.PagedResponse;
import com.quizmanagement.dto.quiz.QuizSummaryDto;
import com.quizmanagement.dto.user.UserProfileDto;
import com.quizmanagement.entity.*;
import com.quizmanagement.enums.AccountStatus;
import com.quizmanagement.enums.AttemptStatus;
import com.quizmanagement.enums.QuizStatus;
import com.quizmanagement.enums.RoleName;
import com.quizmanagement.enums.TokenPurpose;
import com.quizmanagement.exception.BadRequestException;
import com.quizmanagement.exception.ConflictException;
import com.quizmanagement.exception.ResourceNotFoundException;
import com.quizmanagement.mapper.EntityMapper;
import com.quizmanagement.repository.*;
import com.quizmanagement.util.OtpGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final CollegeEmailDomainRepository domainRepository;
    private final AuditLogRepository auditLogRepository;
    private final QuizRepository quizRepository;
    private final QuizAttemptRepository attemptRepository;
    private final ResultRepository resultRepository;
    private final SystemSettingRepository settingRepository;
    private final PasswordEncoder passwordEncoder;
    private final OtpService otpService;
    private final EmailService emailService;
    private final RefreshTokenService refreshTokenService;
    private final AuditLogService auditLogService;
    private final EntityMapper mapper;

    @Value("${app.frontend-base-url:http://localhost:5173}")
    private String frontendBaseUrl;

    @Value("${spring.mail.username:}")
    private String mailUsername;

    @Value("${spring.mail.password:}")
    private String mailPassword;

    @Transactional(readOnly = true)
    public AdminDashboardDto getDashboard() {
        long totalStudents = userRepository.countByRoleName(RoleName.STUDENT);
        long activeStudents = userRepository.countByRoleNameAndAccountStatus(RoleName.STUDENT, AccountStatus.ACTIVE);
        long inactiveStudents = Math.max(0, totalStudents - activeStudents);
        long totalFaculty = userRepository.countByRoleName(RoleName.FACULTY);

        List<Quiz> allQuizzes = quizRepository.findAll();
        long published = allQuizzes.stream().filter(q -> q.getStatus() == QuizStatus.PUBLISHED).count();
        long draft = allQuizzes.stream().filter(q -> q.getStatus() == QuizStatus.DRAFT).count();
        long completedOrArchived = allQuizzes.stream()
                .filter(q -> q.getStatus() == QuizStatus.CLOSED || q.getStatus() == QuizStatus.ARCHIVED)
                .count();
        long totalAttempts = attemptRepository.count();

        List<QuizSummaryDto> recentQuizzes = quizRepository
                .findAll(PageRequest.of(0, 5))
                .getContent()
                .stream()
                .map(q -> mapper.toQuizSummary(q, attemptRepository.countByQuizId(q.getId()), 0))
                .toList();

        List<AuditLogDto> recentActivities = auditLogRepository
                .findAllByOrderByCreatedAtDesc(PageRequest.of(0, 8))
                .getContent()
                .stream()
                .map(mapper::toAuditLogDto)
                .toList();

        return new AdminDashboardDto(
                totalStudents,
                activeStudents,
                inactiveStudents,
                totalFaculty,
                allQuizzes.size(),
                published,
                draft,
                completedOrArchived,
                totalAttempts,
                recentQuizzes,
                recentActivities
        );
    }

    @Transactional(readOnly = true)
    public PagedResponse<UserProfileDto> listUsers(RoleName role, AccountStatus status, String search, Pageable pageable) {
        String normalizedSearch = (search != null && !search.isBlank()) ? search.trim() : null;
        Page<UserProfileDto> page = userRepository.searchUsers(role, status, normalizedSearch, pageable)
                .map(mapper::toUserProfile);
        return PagedResponse.from(page);
    }

    @Transactional(readOnly = true)
    public UserProfileDto getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return mapper.toUserProfile(user);
    }

    @Transactional
    public UserProfileDto updateUserStatus(Long actorId, Long targetUserId, UpdateUserStatusRequest request) {
        User actor = userRepository.findById(actorId)
                .orElseThrow(() -> new ResourceNotFoundException("Actor not found"));
        User target = userRepository.findById(targetUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        boolean targetIsAdmin = target.getRoles().stream().anyMatch(r -> r.getRoleName() == RoleName.SUPER_ADMIN);
        if (targetIsAdmin && request.accountStatus() != AccountStatus.ACTIVE) {
            long activeAdminCount = userRepository.countByRoleNameAndAccountStatus(RoleName.SUPER_ADMIN, AccountStatus.ACTIVE);
            if (activeAdminCount <= 1) {
                throw new BadRequestException("Cannot deactivate the final active Super Admin account");
            }
        }

        target.setAccountStatus(request.accountStatus());
        User saved = userRepository.save(target);

        if (request.accountStatus() == AccountStatus.SUSPENDED) {
            refreshTokenService.revokeAllUserTokens(target.getId());
        }

        auditLogService.record(actor, "USER_STATUS_UPDATED", "USER", saved.getId(),
                "Status changed to " + request.accountStatus() + " for " + saved.getEmail());
        return mapper.toUserProfile(saved);
    }

    @Transactional
    public UserProfileDto updateFacultyDepartment(Long actorId, Long facultyId, UpdateFacultyDepartmentRequest request) {
        User actor = userRepository.findById(actorId)
                .orElseThrow(() -> new ResourceNotFoundException("Actor not found"));
        User faculty = userRepository.findById(facultyId)
                .orElseThrow(() -> new ResourceNotFoundException("Faculty user not found"));
        boolean isFaculty = faculty.getRoles().stream().anyMatch(r -> r.getRoleName() == RoleName.FACULTY);
        if (!isFaculty) {
            throw new BadRequestException("Target user is not a faculty member");
        }
        faculty.setDepartment(request.department() != null && !request.department().isBlank() ? request.department().trim() : null);
        User saved = userRepository.save(faculty);
        auditLogService.record(actor, "FACULTY_DEPARTMENT_UPDATED", "USER", saved.getId(),
                "Assigned department: " + saved.getDepartment());
        return mapper.toUserProfile(saved);
    }

    @Transactional(readOnly = true)
    public String exportStudentsCsv() {
        List<User> students = userRepository.findAllByRole(RoleName.STUDENT, PageRequest.of(0, 1000)).getContent();
        StringBuilder sb = new StringBuilder();
        sb.append("ID,Full Name,Email,Status,Email Verified,Last Login,Created At\n");
        for (User s : students) {
            sb.append(s.getId()).append(',')
                    .append(escapeCsv(s.getFullName())).append(',')
                    .append(escapeCsv(s.getEmail())).append(',')
                    .append(s.getAccountStatus()).append(',')
                    .append(s.isEmailVerified()).append(',')
                    .append(s.getLastLoginAt() != null ? s.getLastLoginAt() : "").append(',')
                    .append(s.getCreatedAt()).append('\n');
        }
        return sb.toString();
    }

    @Transactional
    public UserProfileDto inviteFaculty(Long actorId, FacultyInviteRequest request) {
        User actor = userRepository.findById(actorId)
                .orElseThrow(() -> new ResourceNotFoundException("Actor not found"));

        String normalizedEmail = request.email().trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new ConflictException("An account with this email already exists");
        }

        Role facultyRole = roleRepository.findByRoleName(RoleName.FACULTY)
                .orElseThrow(() -> new IllegalStateException("FACULTY role not initialized"));

        User faculty = User.builder()
                .fullName(request.fullName().trim())
                .email(normalizedEmail)
                .passwordHash(passwordEncoder.encode(OtpGenerator.generateSecureToken()))
                .accountStatus(AccountStatus.INVITED)
                .emailVerified(false)
                .roles(Set.of(facultyRole))
                .build();

        User saved = userRepository.save(faculty);
        String inviteToken = otpService.issueSecureLinkToken(saved, TokenPurpose.FACULTY_INVITE);
        String inviteLink = frontendBaseUrl + "/accept-invite?token=" + inviteToken;

        emailService.sendFacultyInvitationEmail(
                saved.getEmail(), saved.getFullName(), inviteLink, otpService.getInvitationExpirationHours()
        );

        auditLogService.record(actor, "FACULTY_INVITED", "USER", saved.getId(),
                "Invited faculty account for " + saved.getEmail());

        return mapper.toUserProfile(saved);
    }

    @Transactional(readOnly = true)
    public PagedResponse<CollegeEmailDomainResponse> listEmailDomains(Boolean active, String search, Pageable pageable) {
        String normSearch = (search != null && !search.isBlank()) ? search.trim() : null;
        Page<CollegeEmailDomainResponse> page = domainRepository.searchDomains(active, normSearch, pageable)
                .map(mapper::toDomainResponse);
        return PagedResponse.from(page);
    }

    @Transactional
    public CollegeEmailDomainResponse createEmailDomain(Long actorId, CollegeEmailDomainRequest request) {
        User actor = userRepository.findById(actorId)
                .orElseThrow(() -> new ResourceNotFoundException("Actor not found"));
        String normalizedDomain = request.domain().trim().toLowerCase(Locale.ROOT);

        if (domainRepository.existsByDomainIgnoreCase(normalizedDomain)) {
            throw new ConflictException("Domain '" + normalizedDomain + "' is already configured");
        }

        CollegeEmailDomain entity = CollegeEmailDomain.builder()
                .domain(normalizedDomain)
                .collegeName(request.collegeName() != null ? request.collegeName().trim() : null)
                .active(request.active() == null || request.active())
                .build();

        CollegeEmailDomain saved = domainRepository.save(entity);
        auditLogService.record(actor, "EMAIL_DOMAIN_CREATED", "COLLEGE_EMAIL_DOMAIN", saved.getId(),
                "Added domain " + saved.getDomain());
        return mapper.toDomainResponse(saved);
    }

    @Transactional
    public CollegeEmailDomainResponse updateEmailDomain(Long actorId, Long domainId, CollegeEmailDomainRequest request) {
        User actor = userRepository.findById(actorId)
                .orElseThrow(() -> new ResourceNotFoundException("Actor not found"));
        CollegeEmailDomain existing = domainRepository.findById(domainId)
                .orElseThrow(() -> new ResourceNotFoundException("College email domain not found"));

        String normalizedDomain = request.domain().trim().toLowerCase(Locale.ROOT);
        if (!existing.getDomain().equalsIgnoreCase(normalizedDomain)
                && domainRepository.existsByDomainIgnoreCase(normalizedDomain)) {
            throw new ConflictException("Domain '" + normalizedDomain + "' already exists");
        }

        existing.setDomain(normalizedDomain);
        existing.setCollegeName(request.collegeName() != null ? request.collegeName().trim() : null);
        if (request.active() != null) {
            existing.setActive(request.active());
        }

        CollegeEmailDomain saved = domainRepository.save(existing);
        auditLogService.record(actor, "EMAIL_DOMAIN_UPDATED", "COLLEGE_EMAIL_DOMAIN", saved.getId(),
                "Updated domain " + saved.getDomain() + " (active=" + saved.isActive() + ")");
        return mapper.toDomainResponse(saved);
    }

    @Transactional
    public void deleteEmailDomain(Long actorId, Long domainId) {
        User actor = userRepository.findById(actorId)
                .orElseThrow(() -> new ResourceNotFoundException("Actor not found"));
        CollegeEmailDomain existing = domainRepository.findById(domainId)
                .orElseThrow(() -> new ResourceNotFoundException("College email domain not found"));

        long userCount = userRepository.countByEmailDomain(existing.getDomain());
        if (userCount > 0) {
            throw new ConflictException("Cannot remove domain with existing registered users. Deactivate it instead.");
        }

        domainRepository.delete(existing);
        auditLogService.record(actor, "EMAIL_DOMAIN_DELETED", "COLLEGE_EMAIL_DOMAIN", domainId,
                "Deleted domain " + existing.getDomain());
    }

    @Transactional(readOnly = true)
    public PagedResponse<QuizSummaryDto> listAllQuizzes(QuizStatus status, Pageable pageable) {
        Page<Quiz> page = (status != null)
                ? quizRepository.findByStatus(status, pageable)
                : quizRepository.findAll(pageable);
        return PagedResponse.from(page.map(q -> mapper.toQuizSummary(q, attemptRepository.countByQuizId(q.getId()), 0)));
    }

    @Transactional
    public QuizSummaryDto archiveQuizAsAdmin(Long actorId, Long quizId) {
        User actor = userRepository.findById(actorId)
                .orElseThrow(() -> new ResourceNotFoundException("Actor not found"));
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz not found"));
        quiz.setStatus(QuizStatus.ARCHIVED);
        Quiz saved = quizRepository.save(quiz);
        auditLogService.record(actor, "ADMIN_QUIZ_ARCHIVED", "QUIZ", saved.getId(),
                "Admin archived quiz: " + saved.getTitle());
        return mapper.toQuizSummary(saved, attemptRepository.countByQuizId(saved.getId()), 0);
    }

    @Transactional(readOnly = true)
    public PagedResponse<AttemptSummaryDto> listAllAttempts(Pageable pageable) {
        Page<AttemptSummaryDto> page = attemptRepository.findAll(pageable)
                .map(a -> mapper.toAttemptSummary(a, true));
        return PagedResponse.from(page);
    }

    @Transactional(readOnly = true)
    public AdminResultsOverviewDto getResultsOverview(Pageable pageable) {
        List<Result> all = resultRepository.findAll();
        BigDecimal avg = BigDecimal.ZERO;
        BigDecimal passPct = BigDecimal.ZERO;
        BigDecimal failPct = BigDecimal.ZERO;
        if (!all.isEmpty()) {
            BigDecimal sum = all.stream().map(Result::getPercentage).reduce(BigDecimal.ZERO, BigDecimal::add);
            avg = sum.divide(BigDecimal.valueOf(all.size()), 2, RoundingMode.HALF_UP);
            long passed = all.stream().filter(Result::isPassed).count();
            passPct = BigDecimal.valueOf(passed * 100.0 / all.size()).setScale(2, RoundingMode.HALF_UP);
            failPct = BigDecimal.valueOf(100).subtract(passPct).setScale(2, RoundingMode.HALF_UP);
        }
        Page<ResultDto> page = resultRepository.findAll(pageable).map(r -> mapper.toResultDto(r, true));
        return new AdminResultsOverviewDto(all.size(), avg, passPct, failPct, PagedResponse.from(page));
    }

    @Transactional(readOnly = true)
    public AdminAnalyticsDto getPlatformAnalytics() {
        long totalStudents = userRepository.countByRoleName(RoleName.STUDENT);
        long totalFaculty = userRepository.countByRoleName(RoleName.FACULTY);
        List<Quiz> allQuizzes = quizRepository.findAll();
        long totalAttempts = attemptRepository.count();
        List<Result> allResults = resultRepository.findAll();

        BigDecimal completionRate = totalAttempts > 0
                ? BigDecimal.valueOf(allResults.size() * 100.0 / totalAttempts).setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        BigDecimal avgPct = BigDecimal.ZERO;
        if (!allResults.isEmpty()) {
            BigDecimal sum = allResults.stream().map(Result::getPercentage).reduce(BigDecimal.ZERO, BigDecimal::add);
            avgPct = sum.divide(BigDecimal.valueOf(allResults.size()), 2, RoundingMode.HALF_UP);
        }

        List<User> facultyUsers = userRepository.findAllByRole(RoleName.FACULTY, PageRequest.of(0, 500)).getContent();
        Map<String, long[]> deptCounts = new LinkedHashMap<>();
        for (User f : facultyUsers) {
            String dept = (f.getDepartment() != null && !f.getDepartment().isBlank()) ? f.getDepartment() : "Unassigned";
            deptCounts.computeIfAbsent(dept, k -> new long[2])[0]++;
        }
        for (Quiz q : allQuizzes) {
            String dept = (q.getFaculty().getDepartment() != null && !q.getFaculty().getDepartment().isBlank())
                    ? q.getFaculty().getDepartment()
                    : "Unassigned";
            deptCounts.computeIfAbsent(dept, k -> new long[2])[1]++;
        }
        List<AdminAnalyticsDto.DepartmentStat> deptStats = deptCounts.entrySet().stream()
                .map(e -> new AdminAnalyticsDto.DepartmentStat(e.getKey(), e.getValue()[0], e.getValue()[1]))
                .toList();

        List<AdminAnalyticsDto.QuizPerformanceStat> topQuizzes = allQuizzes.stream()
                .map(q -> {
                    long cnt = attemptRepository.countByQuizId(q.getId());
                    List<Result> qr = resultRepository.findAllByQuizId(q.getId());
                    BigDecimal qAvg = BigDecimal.ZERO;
                    if (!qr.isEmpty()) {
                        BigDecimal s = qr.stream().map(Result::getPercentage).reduce(BigDecimal.ZERO, BigDecimal::add);
                        qAvg = s.divide(BigDecimal.valueOf(qr.size()), 2, RoundingMode.HALF_UP);
                    }
                    return new AdminAnalyticsDto.QuizPerformanceStat(q.getId(), q.getTitle(), q.getFaculty().getFullName(), cnt, qAvg);
                })
                .sorted((a, b) -> Long.compare(b.attemptCount(), a.attemptCount()))
                .limit(10)
                .toList();

        return new AdminAnalyticsDto(
                totalStudents,
                totalFaculty,
                allQuizzes.size(),
                totalAttempts,
                allResults.size(),
                completionRate,
                avgPct,
                deptStats,
                topQuizzes
        );
    }

    @Transactional(readOnly = true)
    public String exportPlatformResultsCsv() {
        List<Result> results = resultRepository.findAll();
        StringBuilder sb = new StringBuilder();
        sb.append("Result ID,Quiz Title,Student Name,Student Email,Obtained Marks,Total Marks,Percentage,Passed,Calculated At\n");
        for (Result r : results) {
            QuizAttempt a = r.getAttempt();
            sb.append(r.getId()).append(',')
                    .append(escapeCsv(a.getQuiz().getTitle())).append(',')
                    .append(escapeCsv(a.getStudent().getFullName())).append(',')
                    .append(escapeCsv(a.getStudent().getEmail())).append(',')
                    .append(r.getObtainedMarks()).append(',')
                    .append(r.getTotalMarks()).append(',')
                    .append(r.getPercentage()).append(',')
                    .append(r.isPassed() ? "PASS" : "FAIL").append(',')
                    .append(r.getCalculatedAt()).append('\n');
        }
        return sb.toString();
    }

    @Transactional(readOnly = true)
    public PagedResponse<AuditLogDto> listAuditLogs(Pageable pageable) {
        Page<AuditLogDto> page = auditLogRepository.findAllByOrderByCreatedAtDesc(pageable)
                .map(mapper::toAuditLogDto);
        return PagedResponse.from(page);
    }

    @Transactional(readOnly = true)
    public List<AdminNotificationDto> listNotifications() {
        return auditLogRepository.findAllByOrderByCreatedAtDesc(PageRequest.of(0, 25))
                .getContent()
                .stream()
                .map(log -> new AdminNotificationDto(
                        log.getId(),
                        log.getEntityType(),
                        log.getAction().replace('_', ' '),
                        log.getDetails(),
                        log.getActorUser() != null ? log.getActorUser().getEmail() : "SYSTEM",
                        log.getCreatedAt()
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public SystemSettingsDto getSystemSettings() {
        boolean smtpConfigured = mailUsername != null && !mailUsername.isBlank()
                && mailPassword != null && !mailPassword.isBlank();
        return new SystemSettingsDto(
                getSetting("platform_name", "QuizPro"),
                getSetting("default_result_release_policy", "IMMEDIATE"),
                Integer.parseInt(getSetting("default_quiz_duration_minutes", "30")),
                Integer.parseInt(getSetting("session_timeout_minutes", "15")),
                Boolean.parseBoolean(getSetting("maintenance_mode", "false")),
                smtpConfigured
        );
    }

    @Transactional
    public SystemSettingsDto updateSystemSettings(Long actorId, UpdateSystemSettingsRequest request) {
        User actor = userRepository.findById(actorId)
                .orElseThrow(() -> new ResourceNotFoundException("Actor not found"));

        saveSetting("platform_name", request.platformName().trim());
        saveSetting("default_result_release_policy", request.defaultResultReleasePolicy());
        saveSetting("default_quiz_duration_minutes", String.valueOf(request.defaultQuizDurationMinutes()));
        saveSetting("session_timeout_minutes", String.valueOf(request.sessionTimeoutMinutes()));
        saveSetting("maintenance_mode", String.valueOf(request.maintenanceMode()));

        auditLogService.record(actor, "SYSTEM_SETTINGS_UPDATED", "SYSTEM_SETTINGS", null,
                "Updated platform settings (maintenanceMode=" + request.maintenanceMode() + ")");
        return getSystemSettings();
    }

    private String getSetting(String key, String fallback) {
        return settingRepository.findById(key).map(SystemSetting::getSettingValue).orElse(fallback);
    }

    private void saveSetting(String key, String value) {
        SystemSetting setting = settingRepository.findById(key)
                .orElse(SystemSetting.builder().settingKey(key).build());
        setting.setSettingValue(value);
        settingRepository.save(setting);
    }

    private String escapeCsv(String value) {
        if (value == null) return "";
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
