package com.quizmanagement;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.quizmanagement.dto.admin.CollegeEmailDomainRequest;
import com.quizmanagement.dto.admin.FacultyInviteRequest;
import com.quizmanagement.dto.admin.UpdateUserStatusRequest;
import com.quizmanagement.dto.auth.*;
import com.quizmanagement.dto.quiz.CreateQuestionRequest;
import com.quizmanagement.dto.quiz.CreateQuizRequest;
import com.quizmanagement.entity.CollegeEmailDomain;
import com.quizmanagement.entity.EmailVerificationToken;
import com.quizmanagement.entity.User;
import com.quizmanagement.enums.*;
import com.quizmanagement.repository.CollegeEmailDomainRepository;
import com.quizmanagement.repository.EmailVerificationTokenRepository;
import com.quizmanagement.repository.UserRepository;
import com.quizmanagement.service.EmailService;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthAndSecurityIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CollegeEmailDomainRepository domainRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailVerificationTokenRepository tokenRepository;

    @MockitoBean
    private EmailService emailService;

    @Value("${app.jwt.secret}")
    private String jwtSecret;

    @BeforeEach
    void setup() {
        when(emailService.sendOtpEmail(anyString(), anyString(), anyString(), anyInt()))
                .thenReturn(new EmailService.EmailDispatchResult(true, "mocked"));
        when(emailService.sendFacultyInvitationEmail(anyString(), anyString(), anyString(), anyInt()))
                .thenReturn(new EmailService.EmailDispatchResult(true, "mocked"));
        when(emailService.sendPasswordResetEmail(anyString(), anyString(), anyString(), anyInt()))
                .thenReturn(new EmailService.EmailDispatchResult(true, "mocked"));

        if (!domainRepository.existsByDomainIgnoreCase("anits.edu.in")) {
            domainRepository.save(CollegeEmailDomain.builder()
                    .domain("anits.edu.in")
                    .collegeName("ANITS")
                    .active(true)
                    .build());
        }
    }

    @Test
    void studentRegistrationOtpVerificationLoginRefreshAndLogoutFlow() throws Exception {
        String email = "arjun.student@anits.edu.in";

        StudentRegisterRequest regReq = new StudentRegisterRequest(
                "Arjun Student", email, "Student@123", "Student@123"
        );

        mockMvc.perform(post("/api/v1/auth/register/student")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(regReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true));

        // Duplicate email rejected
        mockMvc.perform(post("/api/v1/auth/register/student")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(regReq)))
                .andExpect(status().isConflict());

        // Capture OTP
        ArgumentCaptor<String> otpCaptor = ArgumentCaptor.forClass(String.class);
        verify(emailService, atLeastOnce()).sendOtpEmail(eq(email), anyString(), otpCaptor.capture(), anyInt());
        String otp = otpCaptor.getValue();

        // Wrong OTP rejected
        mockMvc.perform(post("/api/v1/auth/verify-otp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new VerifyOtpRequest(email, "000000"))))
                .andExpect(status().isBadRequest());

        // Valid OTP activates account
        mockMvc.perform(post("/api/v1/auth/verify-otp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new VerifyOtpRequest(email, otp))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        // Invalid credentials rejected
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest(email, "WrongPass@1", RoleName.STUDENT))))
                .andExpect(status().isUnauthorized());

        // Valid login returns accessToken + HttpOnly refresh cookie
        MvcResult loginResult = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest(email, "Student@123", RoleName.STUDENT))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.accessToken").isNotEmpty())
                .andReturn();

        Cookie refreshCookie = loginResult.getResponse().getCookie("quizpro_refresh_token");
        assertThat(refreshCookie).isNotNull();
        assertThat(refreshCookie.isHttpOnly()).isTrue();

        String accessToken = objectMapper.readTree(loginResult.getResponse().getContentAsString())
                .path("data").path("accessToken").asText();

        // Access /users/me with valid token
        mockMvc.perform(get("/api/v1/users/me")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.email").value(email));

        // Refresh rotation
        MvcResult refreshResult = mockMvc.perform(post("/api/v1/auth/refresh")
                        .cookie(refreshCookie))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.accessToken").isNotEmpty())
                .andReturn();

        Cookie rotatedCookie = refreshResult.getResponse().getCookie("quizpro_refresh_token");
        assertThat(rotatedCookie).isNotNull();
        assertThat(rotatedCookie.getValue()).isNotEqualTo(refreshCookie.getValue());

        // Reuse of old revoked refresh token must be rejected
        mockMvc.perform(post("/api/v1/auth/refresh")
                        .cookie(refreshCookie))
                .andExpect(status().isUnauthorized());

        // Logout clears cookie
        mockMvc.perform(post("/api/v1/auth/logout")
                        .cookie(rotatedCookie))
                .andExpect(status().isOk());
    }

    @Test
    void invalidDomainAndExpiredOtpAreRejected() throws Exception {
        StudentRegisterRequest badDomainReq = new StudentRegisterRequest(
                "External User", "user@gmail.com", "Student@123", "Student@123"
        );

        mockMvc.perform(post("/api/v1/auth/register/student")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(badDomainReq)))
                .andExpect(status().isBadRequest());

        // Register valid user then expire OTP in DB
        String email = "expired.otp@anits.edu.in";
        mockMvc.perform(post("/api/v1/auth/register/student")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new StudentRegisterRequest("Exp Student", email, "Student@123", "Student@123"))))
                .andExpect(status().isCreated());

        ArgumentCaptor<String> otpCaptor = ArgumentCaptor.forClass(String.class);
        verify(emailService, atLeastOnce()).sendOtpEmail(eq(email), anyString(), otpCaptor.capture(), anyInt());
        String otp = otpCaptor.getValue();

        User user = userRepository.findByEmailIgnoreCase(email).orElseThrow();
        EmailVerificationToken token = tokenRepository
                .findTopByUserIdAndPurposeAndInvalidatedFalseOrderByCreatedAtDesc(user.getId(), TokenPurpose.REGISTER_OTP)
                .orElseThrow();
        token.setExpiresAt(LocalDateTime.now().minusMinutes(1));
        tokenRepository.save(token);

        mockMvc.perform(post("/api/v1/auth/verify-otp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new VerifyOtpRequest(email, otp))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("OTP has expired. Please request a new verification code."));
    }

    @Test
    void roleBasedAuthorizationOwnershipAndDisabledAccountChecks() throws Exception {
        // 1. Login as Super Admin (bootstrapped from application-test.yml)
        String adminToken = loginAndGetToken("superadmin@quizpro.edu", "Admin@TestPassword123!", RoleName.SUPER_ADMIN);

        // 2. Super Admin invites Faculty 1 & Faculty 2
        String fac1Token = provisionAndLoginFaculty(adminToken, "Prof One", "prof1@anits.edu.in");
        String fac2Token = provisionAndLoginFaculty(adminToken, "Prof Two", "prof2@anits.edu.in");

        // 3. Register & verify Student 1 & Student 2
        String stu1Token = registerVerifyAndLoginStudent("Student One", "stu1@anits.edu.in");
        String stu2Token = registerVerifyAndLoginStudent("Student Two", "stu2@anits.edu.in");

        // Student accessing admin API -> 403
        mockMvc.perform(get("/api/v1/admin/users")
                        .header("Authorization", "Bearer " + stu1Token))
                .andExpect(status().isForbidden());

        // Student accessing faculty API -> 403
        mockMvc.perform(post("/api/v1/quizzes")
                        .header("Authorization", "Bearer " + stu1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CreateQuizRequest(
                                "Unauthorized Quiz", "desc", "inst", null, 20, 0, null, null, 1, false, java.math.BigDecimal.ZERO, false, false, ResultReleasePolicy.IMMEDIATE, null))))
                .andExpect(status().isForbidden());

        // Faculty accessing admin API -> 403
        mockMvc.perform(post("/api/v1/admin/email-domains")
                        .header("Authorization", "Bearer " + fac1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CollegeEmailDomainRequest("evil.com", "Evil", true))))
                .andExpect(status().isForbidden());

        // Faculty 1 creates a private DRAFT quiz
        MvcResult quizRes = mockMvc.perform(post("/api/v1/quizzes")
                        .header("Authorization", "Bearer " + fac1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CreateQuizRequest(
                                "Java Concurrency", "desc", "inst", null, 30, 0, null, null, 1, false, java.math.BigDecimal.ZERO, false, false, ResultReleasePolicy.IMMEDIATE, null))))
                .andExpect(status().isCreated())
                .andReturn();
        Long quizId = objectMapper.readTree(quizRes.getResponse().getContentAsString()).path("data").path("id").asLong();

        // Faculty 2 accessing Faculty 1's quiz -> 403
        mockMvc.perform(get("/api/v1/quizzes/" + quizId)
                        .header("Authorization", "Bearer " + fac2Token))
                .andExpect(status().isForbidden());

        // Faculty 1 adds question & publishes quiz
        mockMvc.perform(post("/api/v1/quizzes/" + quizId + "/questions")
                        .header("Authorization", "Bearer " + fac1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CreateQuestionRequest(
                                "What is a Thread?", QuestionType.MCQ, 5, "Lightweight process", 1,
                                List.of(
                                        new CreateQuestionRequest.OptionInput("Lightweight process", true, 1),
                                        new CreateQuestionRequest.OptionInput("Database table", false, 2)
                                )))))
                .andExpect(status().isCreated());

        mockMvc.perform(put("/api/v1/quizzes/" + quizId)
                        .header("Authorization", "Bearer " + fac1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Java Concurrency\",\"durationMinutes\":30,\"maxAttempts\":1,\"shuffleQuestions\":false,\"shuffleOptions\":false,\"status\":\"PUBLISHED\"}"))
                .andExpect(status().isOk());

        // Student 1 starts attempt; Student 2 cannot access Student 1's attempt -> 403
        MvcResult attemptRes = mockMvc.perform(post("/api/v1/quizzes/" + quizId + "/attempts")
                        .header("Authorization", "Bearer " + stu1Token))
                .andExpect(status().isCreated())
                .andReturn();
        Long attemptId = objectMapper.readTree(attemptRes.getResponse().getContentAsString()).path("data").path("id").asLong();

        mockMvc.perform(get("/api/v1/attempts/" + attemptId)
                        .header("Authorization", "Bearer " + stu2Token))
                .andExpect(status().isForbidden());

        // Invalid / expired JWT rejected -> 401
        mockMvc.perform(get("/api/v1/users/me")
                        .header("Authorization", "Bearer invalid.jwt.token"))
                .andExpect(status().isUnauthorized());

        String expiredJwt = Jwts.builder()
                .subject("stu1@anits.edu.in")
                .issuedAt(new Date(System.currentTimeMillis() - 120_000))
                .expiration(new Date(System.currentTimeMillis() - 60_000))
                .signWith(Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8)))
                .compact();

        mockMvc.perform(get("/api/v1/users/me")
                        .header("Authorization", "Bearer " + expiredJwt))
                .andExpect(status().isUnauthorized());

        // Suspended account rejected immediately even with valid JWT
        User stu1 = userRepository.findByEmailIgnoreCase("stu1@anits.edu.in").orElseThrow();
        mockMvc.perform(put("/api/v1/admin/users/" + stu1.getId() + "/status")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UpdateUserStatusRequest(AccountStatus.SUSPENDED))))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/users/me")
                        .header("Authorization", "Bearer " + stu1Token))
                .andExpect(status().isUnauthorized());
    }

    private String loginAndGetToken(String email, String password, RoleName role) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest(email, password, role))))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode root = objectMapper.readTree(res.getResponse().getContentAsString());
        return root.path("data").path("accessToken").asText();
    }

    private String provisionAndLoginFaculty(String adminToken, String name, String email) throws Exception {
        mockMvc.perform(post("/api/v1/admin/faculty/invite")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new FacultyInviteRequest(name, email))))
                .andExpect(status().isCreated());

        ArgumentCaptor<String> linkCaptor = ArgumentCaptor.forClass(String.class);
        verify(emailService, atLeastOnce()).sendFacultyInvitationEmail(eq(email), anyString(), linkCaptor.capture(), anyInt());
        String inviteLink = linkCaptor.getValue();
        String inviteToken = inviteLink.substring(inviteLink.indexOf("token=") + 6);

        mockMvc.perform(post("/api/v1/auth/accept-invite")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new AcceptInviteRequest(inviteToken, "Faculty@123", "Faculty@123"))))
                .andExpect(status().isOk());

        return loginAndGetToken(email, "Faculty@123", RoleName.FACULTY);
    }

    private String registerVerifyAndLoginStudent(String name, String email) throws Exception {
        mockMvc.perform(post("/api/v1/auth/register/student")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new StudentRegisterRequest(name, email, "Student@123", "Student@123"))))
                .andExpect(status().isCreated());

        ArgumentCaptor<String> otpCaptor = ArgumentCaptor.forClass(String.class);
        verify(emailService, atLeastOnce()).sendOtpEmail(eq(email), anyString(), otpCaptor.capture(), anyInt());

        mockMvc.perform(post("/api/v1/auth/verify-otp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new VerifyOtpRequest(email, otpCaptor.getValue()))))
                .andExpect(status().isOk());

        return loginAndGetToken(email, "Student@123", RoleName.STUDENT);
    }
}
