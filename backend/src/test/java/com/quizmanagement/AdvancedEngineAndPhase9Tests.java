package com.quizmanagement;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.quizmanagement.dto.admin.FacultyInviteRequest;
import com.quizmanagement.dto.attempt.SubmitAnswerRequest;
import com.quizmanagement.dto.attempt.SubmitAttemptRequest;
import com.quizmanagement.dto.auth.*;
import com.quizmanagement.dto.faculty.ManualGradeRequest;
import com.quizmanagement.dto.quiz.CreateQuestionRequest;
import com.quizmanagement.dto.quiz.CreateQuizRequest;
import com.quizmanagement.entity.CollegeEmailDomain;
import com.quizmanagement.enums.DifficultyLevel;
import com.quizmanagement.enums.QuestionType;
import com.quizmanagement.enums.ResultReleasePolicy;
import com.quizmanagement.enums.RoleName;
import com.quizmanagement.repository.CollegeEmailDomainRepository;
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

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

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
class AdvancedEngineAndPhase9Tests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CollegeEmailDomainRepository domainRepository;

    @MockitoBean
    private EmailService emailService;

    @BeforeEach
    void setup() {
        when(emailService.sendOtpEmail(anyString(), anyString(), anyString(), anyInt()))
                .thenReturn(new EmailService.EmailDispatchResult(true, "mocked"));
        when(emailService.sendFacultyInvitationEmail(anyString(), anyString(), anyString(), anyInt()))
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
    void mixedQuestionTypesManualGradingLeaderboardCertificatesAndReports() throws Exception {
        String adminToken = login("superadmin@quizpro.edu", "Admin@TestPassword123!", RoleName.SUPER_ADMIN);
        String facToken = inviteAndLoginFaculty(adminToken, "Dr. Phase8", "phase8.fac@anits.edu.in");
        String stuToken = registerAndLoginStudent("Kiran Phase8", "kiran.p8@anits.edu.in");

        // 1. Create Quiz with Leaderboard & Certificates enabled
        MvcResult quizRes = mockMvc.perform(post("/api/v1/quizzes")
                        .header("Authorization", "Bearer " + facToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CreateQuizRequest(
                                "Mixed Engine Assessment", "Phase 8 & 9", "Answer all", "CS",
                                45, 10, LocalDateTime.now().minusMinutes(5), LocalDateTime.now().plusHours(2),
                                1, false, BigDecimal.ZERO, false, false,
                                ResultReleasePolicy.IMMEDIATE, "anits.edu.in",
                                true, false, true, new BigDecimal("50.00")
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        Long quizId = objectMapper.readTree(quizRes.getResponse().getContentAsString()).path("data").path("id").asLong();

        // 2. Add MULTIPLE_CHOICE with partial marking
        Long mcId = addQuestion(facToken, quizId, new CreateQuestionRequest(
                "Select prime numbers", QuestionType.MULTIPLE_CHOICE, 4, "2 and 3", 1,
                List.of(
                        new CreateQuestionRequest.OptionInput("2", true, 1),
                        new CreateQuestionRequest.OptionInput("3", true, 2),
                        new CreateQuestionRequest.OptionInput("4", false, 3)
                ),
                DifficultyLevel.MEDIUM, BigDecimal.ZERO, true, null, null,
                true, true, false, null, null, null, null, null
        ));

        // 3. Add SHORT_ANSWER (case-insensitive, whitespace-normalized)
        Long saId = addQuestion(facToken, quizId, new CreateQuestionRequest(
                "Capital of India?", QuestionType.SHORT_ANSWER, 2, null, 2, null,
                DifficultyLevel.EASY, BigDecimal.ZERO, true, null, null,
                false, true, false, null, null, null, null,
                "{\"acceptedAnswers\":[\"New Delhi\"]}"
        ));

        // 4. Add NUMERICAL_ANSWER with tolerance
        Long numId = addQuestion(facToken, quizId, new CreateQuestionRequest(
                "Approximate value of Pi?", QuestionType.NUMERICAL_ANSWER, 2, null, 3, null,
                DifficultyLevel.EASY, BigDecimal.ZERO, true, null, null,
                false, true, false, null, new BigDecimal("3.14"), new BigDecimal("0.02"), "", null
        ));

        // 5. Add FILL_IN_THE_BLANK
        Long fibId = addQuestion(facToken, quizId, new CreateQuestionRequest(
                "Java runs on the ___.", QuestionType.FILL_IN_THE_BLANK, 2, null, 4, null,
                DifficultyLevel.EASY, BigDecimal.ZERO, true, null, null,
                false, true, false, null, null, null, null,
                "{\"blanks\":[[\"JVM\",\"Java Virtual Machine\"]]}"
        ));

        // 6. Add MATCH_THE_FOLLOWING
        Long matchId = addQuestion(facToken, quizId, new CreateQuestionRequest(
                "Match protocol to port", QuestionType.MATCH_THE_FOLLOWING, 2, null, 5, null,
                DifficultyLevel.MEDIUM, BigDecimal.ZERO, true, null, null,
                false, true, false, null, null, null, null,
                "{\"matchPairs\":[{\"left\":\"HTTP\",\"right\":\"80\"},{\"left\":\"HTTPS\",\"right\":\"443\"}]}"
        ));

        // 7. Add LONG_ANSWER (manual grading)
        Long laId = addQuestion(facToken, quizId, new CreateQuestionRequest(
                "Explain ACID properties.", QuestionType.LONG_ANSWER, 4, null, 6, null,
                DifficultyLevel.HARD, BigDecimal.ZERO, true, null, null,
                false, false, false, 200, null, null, null, null
        ));

        mockMvc.perform(post("/api/v1/quizzes/" + quizId + "/publish")
                        .header("Authorization", "Bearer " + facToken))
                .andExpect(status().isOk());

        // 8. Student starts attempt
        MvcResult attRes = mockMvc.perform(post("/api/v1/quizzes/" + quizId + "/attempts")
                        .header("Authorization", "Bearer " + stuToken))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode attData = objectMapper.readTree(attRes.getResponse().getContentAsString()).path("data");
        Long attemptId = attData.path("id").asLong();

        // Pick only option "2" for MULTIPLE_CHOICE (half of correct -> partial 2.00 marks)
        Long opt2Id = findOptionId(attData.path("questions"), mcId, "2");

        SubmitAttemptRequest submitReq = new SubmitAttemptRequest(List.of(
                new SubmitAnswerRequest(mcId, null, false, "[" + opt2Id + "]", null, null),
                new SubmitAnswerRequest(saId, null, false, null, "  new   delhi ", null),
                new SubmitAnswerRequest(numId, null, false, null, "3.15", null),
                new SubmitAnswerRequest(fibId, null, false, null, null, "[\"jvm\"]"),
                new SubmitAnswerRequest(matchId, null, false, null, null, objectMapper.writeValueAsString(Map.of("HTTP", "80", "HTTPS", "443"))),
                new SubmitAnswerRequest(laId, null, false, null, "Atomicity, Consistency, Isolation, Durability.", null)
        ));

        // Submit -> autoMarks = 2 + 2 + 2 + 2 + 2 = 10.00, pendingManualGrading = true
        mockMvc.perform(post("/api/v1/attempts/" + attemptId + "/submit")
                        .header("Authorization", "Bearer " + stuToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(submitReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.autoMarks").value(10.0))
                .andExpect(jsonPath("$.data.pendingManualGrading").value(true))
                .andExpect(jsonPath("$.data.evaluationStatus").value("PENDING_MANUAL"));

        // 9. Faculty lists pending grading and grades LONG_ANSWER (4 marks)
        MvcResult pendingRes = mockMvc.perform(get("/api/v1/faculty/grading/pending")
                        .header("Authorization", "Bearer " + facToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].questionId").value(laId))
                .andReturn();
        Long answerId = objectMapper.readTree(pendingRes.getResponse().getContentAsString())
                .path("data").get(0).path("attemptAnswerId").asLong();

        mockMvc.perform(post("/api/v1/faculty/grading/answers/" + answerId)
                        .header("Authorization", "Bearer " + facToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ManualGradeRequest(new BigDecimal("4.00"), "Well explained"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.obtainedMarks").value(14.0))
                .andExpect(jsonPath("$.data.evaluationStatus").value("FINAL"))
                .andExpect(jsonPath("$.data.passed").value(true));

        // 10. Achievements & Leaderboard
        mockMvc.perform(get("/api/v1/student/achievements")
                        .header("Authorization", "Bearer " + stuToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].code").value("FIRST_QUIZ"));

        mockMvc.perform(get("/api/v1/leaderboards/quiz/" + quizId)
                        .header("Authorization", "Bearer " + stuToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].rank").value(1));

        // 11. Certificate issuance, public QR verification, and Admin revocation
        MvcResult certRes = mockMvc.perform(post("/api/v1/certificates/issue/" + attemptId)
                        .header("Authorization", "Bearer " + stuToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.certificateUid").isNotEmpty())
                .andReturn();
        JsonNode certData = objectMapper.readTree(certRes.getResponse().getContentAsString()).path("data");
        Long certId = certData.path("id").asLong();
        String certUid = certData.path("certificateUid").asText();

        mockMvc.perform(get("/api/v1/certificates/verify/" + certUid))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.valid").value(true))
                .andExpect(jsonPath("$.data.studentName").value("Kiran Phase8"));

        mockMvc.perform(get("/api/v1/certificates/" + certUid + "/qr"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_PNG));

        mockMvc.perform(post("/api/v1/admin/certificates/" + certId + "/revoke")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"reason\":\"Audit test\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.revoked").value(true));

        mockMvc.perform(get("/api/v1/certificates/verify/" + certUid))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.valid").value(false));

        // 12. PDF & Excel exports
        MvcResult pdfRes = mockMvc.perform(get("/api/v1/reports/student/pdf")
                        .header("Authorization", "Bearer " + stuToken))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andReturn();
        assertThat(pdfRes.getResponse().getContentAsByteArray().length).isGreaterThan(100);

        MvcResult xlsxRes = mockMvc.perform(get("/api/v1/reports/quiz/" + quizId + "/xlsx")
                        .header("Authorization", "Bearer " + facToken))
                .andExpect(status().isOk())
                .andReturn();
        assertThat(xlsxRes.getResponse().getContentAsByteArray().length).isGreaterThan(100);
    }

    private Long addQuestion(String token, Long quizId, CreateQuestionRequest req) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/v1/quizzes/" + quizId + "/questions")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString()).path("data").path("id").asLong();
    }

    private Long findOptionId(JsonNode questions, Long questionId, String text) {
        for (JsonNode q : questions) {
            if (q.path("id").asLong() == questionId) {
                for (JsonNode o : q.path("options")) {
                    if (text.equals(o.path("optionText").asText())) return o.path("id").asLong();
                }
            }
        }
        throw new IllegalStateException("Option not found");
    }

    private String login(String email, String password, RoleName role) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest(email, password, role))))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString()).path("data").path("accessToken").asText();
    }

    private String inviteAndLoginFaculty(String adminToken, String name, String email) throws Exception {
        mockMvc.perform(post("/api/v1/admin/faculty/invite")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new FacultyInviteRequest(name, email))))
                .andExpect(status().isCreated());
        ArgumentCaptor<String> linkCaptor = ArgumentCaptor.forClass(String.class);
        verify(emailService, atLeastOnce()).sendFacultyInvitationEmail(eq(email), anyString(), linkCaptor.capture(), anyInt());
        String token = linkCaptor.getValue().substring(linkCaptor.getValue().indexOf("token=") + 6);
        mockMvc.perform(post("/api/v1/auth/accept-invite")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new AcceptInviteRequest(token, "Faculty@123", "Faculty@123"))))
                .andExpect(status().isOk());
        return login(email, "Faculty@123", RoleName.FACULTY);
    }

    private String registerAndLoginStudent(String name, String email) throws Exception {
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
        return login(email, "Student@123", RoleName.STUDENT);
    }
}
