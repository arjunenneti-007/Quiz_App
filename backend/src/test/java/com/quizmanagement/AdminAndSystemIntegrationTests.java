package com.quizmanagement;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.quizmanagement.dto.admin.*;
import com.quizmanagement.dto.auth.*;
import com.quizmanagement.enums.AccountStatus;
import com.quizmanagement.enums.RoleName;
import com.quizmanagement.repository.CollegeEmailDomainRepository;
import com.quizmanagement.repository.UserRepository;
import com.quizmanagement.service.EmailService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AdminAndSystemIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CollegeEmailDomainRepository domainRepository;

    @Autowired
    private UserRepository userRepository;

    @MockitoBean
    private EmailService emailService;

    @BeforeEach
    void setup() {
        when(emailService.sendOtpEmail(anyString(), anyString(), anyString(), anyInt()))
                .thenReturn(new EmailService.EmailDispatchResult(true, "mocked"));
        when(emailService.sendFacultyInvitationEmail(anyString(), anyString(), anyString(), anyInt()))
                .thenReturn(new EmailService.EmailDispatchResult(true, "mocked"));
    }

    @Test
    void superAdminWorkflowsDomainsFinalAdminProtectionAndAuditLogs() throws Exception {
        String adminToken = login("superadmin@quizpro.edu", "Admin@TestPassword123!", RoleName.SUPER_ADMIN);
        Long adminId = userRepository.findByEmailIgnoreCase("superadmin@quizpro.edu").orElseThrow().getId();

        // 1. Final Super Admin cannot be suspended
        mockMvc.perform(put("/api/v1/admin/users/" + adminId + "/status")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UpdateUserStatusRequest(AccountStatus.SUSPENDED))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Cannot deactivate the final active Super Admin account"));

        // 2. Email Domain Management: Create, Duplicate rejected, Register student, Deactivate blocks new registrations
        MvcResult domRes = mockMvc.perform(post("/api/v1/admin/email-domains")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CollegeEmailDomainRequest("vitam.edu.in", "VITAM", true))))
                .andExpect(status().isCreated())
                .andReturn();
        Long domainId = objectMapper.readTree(domRes.getResponse().getContentAsString()).path("data").path("id").asLong();

        // Duplicate domain rejected -> 409
        mockMvc.perform(post("/api/v1/admin/email-domains")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CollegeEmailDomainRequest("vitam.edu.in", "VITAM", true))))
                .andExpect(status().isConflict());

        // Student registers using vitam.edu.in
        mockMvc.perform(post("/api/v1/auth/register/student")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new StudentRegisterRequest(
                                "Sita Student", "sita@vitam.edu.in", "Student@123", "Student@123"))))
                .andExpect(status().isCreated());

        // Safe delete rejected because student uses domain -> 409
        mockMvc.perform(delete("/api/v1/admin/email-domains/" + domainId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isConflict());

        // Deactivate domain -> existing student remains, new registration blocked
        mockMvc.perform(put("/api/v1/admin/email-domains/" + domainId)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CollegeEmailDomainRequest("vitam.edu.in", "VITAM", false))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.active").value(false));

        mockMvc.perform(post("/api/v1/auth/register/student")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new StudentRegisterRequest(
                                "Blocked Student", "blocked@vitam.edu.in", "Student@123", "Student@123"))))
                .andExpect(status().isBadRequest());

        // Unused domain can be safely deleted
        MvcResult unusedDom = mockMvc.perform(post("/api/v1/admin/email-domains")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CollegeEmailDomainRequest("temp.edu.in", "Temp", true))))
                .andExpect(status().isCreated())
                .andReturn();
        Long unusedId = objectMapper.readTree(unusedDom.getResponse().getContentAsString()).path("data").path("id").asLong();

        mockMvc.perform(delete("/api/v1/admin/email-domains/" + unusedId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());

        // 3. Faculty invite & department assignment
        MvcResult invRes = mockMvc.perform(post("/api/v1/admin/faculty/invite")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new FacultyInviteRequest("Dr. Rao", "rao@vitam.edu.in"))))
                .andExpect(status().isCreated())
                .andReturn();
        Long facId = objectMapper.readTree(invRes.getResponse().getContentAsString()).path("data").path("id").asLong();

        mockMvc.perform(put("/api/v1/admin/faculty/" + facId + "/department")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UpdateFacultyDepartmentRequest("CSE"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.department").value("CSE"));

        // 4. Dashboard, Analytics, Results Overview, Audit Logs, Notifications, Settings & Exports
        mockMvc.perform(get("/api/v1/admin/dashboard")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalStudents").isNumber());

        mockMvc.perform(get("/api/v1/admin/analytics")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.departmentStats").isArray());

        mockMvc.perform(get("/api/v1/admin/results")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalEvaluatedAttempts").isNumber());

        mockMvc.perform(get("/api/v1/admin/audit-logs")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content").isNotEmpty());

        mockMvc.perform(get("/api/v1/admin/notifications")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isNotEmpty());

        MvcResult settingsRes = mockMvc.perform(get("/api/v1/admin/settings")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.platformName").value("QuizPro"))
                .andReturn();
        String settingsBody = settingsRes.getResponse().getContentAsString();
        assertThat(settingsBody).doesNotContain("secret");

        mockMvc.perform(put("/api/v1/admin/settings")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UpdateSystemSettingsRequest(
                                "QuizPro Campus", "AFTER_CLOSE", 45, 20, false))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.platformName").value("QuizPro Campus"));

        mockMvc.perform(get("/api/v1/admin/students/export")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(content().contentType("text/csv"));

        mockMvc.perform(get("/api/v1/admin/analytics/export")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(content().contentType("text/csv"));
    }

    private String login(String email, String password, RoleName role) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest(email, password, role))))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode root = objectMapper.readTree(res.getResponse().getContentAsString());
        return root.path("data").path("accessToken").asText();
    }
}
