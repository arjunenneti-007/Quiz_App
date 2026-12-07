package com.quizmanagement;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.quizmanagement.dto.admin.FacultyInviteRequest;
import com.quizmanagement.dto.attempt.SubmitAnswerRequest;
import com.quizmanagement.dto.auth.AcceptInviteRequest;
import com.quizmanagement.dto.auth.LoginRequest;
import com.quizmanagement.dto.auth.StudentRegisterRequest;
import com.quizmanagement.dto.auth.VerifyOtpRequest;
import com.quizmanagement.dto.quiz.CreateQuestionBankItemRequest;
import com.quizmanagement.dto.quiz.CreateQuestionRequest;
import com.quizmanagement.dto.quiz.CreateQuizRequest;
import com.quizmanagement.dto.quiz.ReorderQuestionsRequest;
import com.quizmanagement.entity.CollegeEmailDomain;
import com.quizmanagement.entity.QuizAttempt;
import com.quizmanagement.enums.QuestionType;
import com.quizmanagement.enums.ResultReleasePolicy;
import com.quizmanagement.enums.RoleName;
import com.quizmanagement.repository.CollegeEmailDomainRepository;
import com.quizmanagement.repository.QuizAttemptRepository;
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
class StudentAndFacultyWorkflowTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CollegeEmailDomainRepository domainRepository;

    @Autowired
    private QuizAttemptRepository attemptRepository;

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
    void endToEndFacultyQuizCreationAndStudentAttemptWorkflow() throws Exception {
        String adminToken = login("superadmin@quizpro.edu", "Admin@TestPassword123!", RoleName.SUPER_ADMIN);
        String facultyToken = inviteAndLoginFaculty(adminToken, "Dr. Priya", "priya.fac@anits.edu.in");
        String studentToken = registerAndLoginStudent("Ravi Student", "ravi.stu@anits.edu.in");

        // 1. Faculty creates quiz with negative marking
        MvcResult quizRes = mockMvc.perform(post("/api/v1/quizzes")
                        .header("Authorization", "Bearer " + facultyToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CreateQuizRequest(
                                "Algorithms Midterm",
                                "Sorting and graphs",
                                "Read carefully",
                                "Computer Science",
                                30,
                                5,
                                LocalDateTime.now().minusMinutes(5),
                                LocalDateTime.now().plusHours(2),
                                2,
                                true,
                                new BigDecimal("1.00"),
                                false,
                                false,
                                ResultReleasePolicy.IMMEDIATE,
                                "anits.edu.in"
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        Long quizId = objectMapper.readTree(quizRes.getResponse().getContentAsString()).path("data").path("id").asLong();

        // 2. Faculty adds question directly & imports one from Question Bank
        MvcResult q1Res = mockMvc.perform(post("/api/v1/quizzes/" + quizId + "/questions")
                        .header("Authorization", "Bearer " + facultyToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CreateQuestionRequest(
                                "Time complexity of Binary Search?", QuestionType.MCQ, 5, "Halves search space", 1,
                                List.of(
                                        new CreateQuestionRequest.OptionInput("O(log n)", true, 1),
                                        new CreateQuestionRequest.OptionInput("O(n^2)", false, 2)
                                )))))
                .andExpect(status().isCreated())
                .andReturn();
        Long q1Id = objectMapper.readTree(q1Res.getResponse().getContentAsString()).path("data").path("id").asLong();

        MvcResult bankRes = mockMvc.perform(post("/api/v1/faculty/question-bank")
                        .header("Authorization", "Bearer " + facultyToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CreateQuestionBankItemRequest(
                                "Computer Science",
                                "Which structure uses FIFO?",
                                QuestionType.MCQ,
                                5,
                                "Queue is FIFO",
                                List.of(
                                        new CreateQuestionRequest.OptionInput("Queue", true, 1),
                                        new CreateQuestionRequest.OptionInput("Stack", false, 2)
                                )))))
                .andExpect(status().isCreated())
                .andReturn();
        Long bankId = objectMapper.readTree(bankRes.getResponse().getContentAsString()).path("data").path("id").asLong();

        MvcResult q2Res = mockMvc.perform(post("/api/v1/faculty/question-bank/" + bankId + "/import/" + quizId)
                        .header("Authorization", "Bearer " + facultyToken))
                .andExpect(status().isCreated())
                .andReturn();
        Long q2Id = objectMapper.readTree(q2Res.getResponse().getContentAsString()).path("data").path("id").asLong();

        // Reorder questions
        mockMvc.perform(put("/api/v1/quizzes/" + quizId + "/questions/reorder")
                        .header("Authorization", "Bearer " + facultyToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ReorderQuestionsRequest(List.of(q2Id, q1Id)))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].id").value(q2Id));

        // 3. Publish quiz
        mockMvc.perform(post("/api/v1/quizzes/" + quizId + "/publish")
                        .header("Authorization", "Bearer " + facultyToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("PUBLISHED"))
                .andExpect(jsonPath("$.data.totalMarks").value(10));

        // 4. Student sees quiz in listing & detail WITHOUT correct answers
        mockMvc.perform(get("/api/v1/quizzes?search=Algorithms")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].title").value("Algorithms Midterm"));

        MvcResult studentDetail = mockMvc.perform(get("/api/v1/quizzes/" + quizId)
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.eligibleToAttempt").value(true))
                .andReturn();
        JsonNode qNodes = objectMapper.readTree(studentDetail.getResponse().getContentAsString()).path("data").path("questions");
        assertThat(qNodes.get(0).path("options").get(0).path("isCorrect").isNull()).isTrue();

        // 5. Student starts attempt, saves answers incrementally, resumes without duplicate attempt
        MvcResult startRes = mockMvc.perform(post("/api/v1/quizzes/" + quizId + "/attempts")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode attemptData = objectMapper.readTree(startRes.getResponse().getContentAsString()).path("data");
        Long attemptId = attemptData.path("id").asLong();

        // Resuming returns the same attemptId
        mockMvc.perform(post("/api/v1/quizzes/" + quizId + "/attempts")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.id").value(attemptId));

        // Find correct option for q1 and wrong option for q2
        Long q1CorrectOpt = findOptionId(attemptData.path("questions"), q1Id, "O(log n)");
        Long q2WrongOpt = findOptionId(attemptData.path("questions"), q2Id, "Stack");

        mockMvc.perform(put("/api/v1/attempts/" + attemptId + "/answers")
                        .header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new SubmitAnswerRequest(q1Id, q1CorrectOpt, false))))
                .andExpect(status().isOk());

        mockMvc.perform(put("/api/v1/attempts/" + attemptId + "/answers")
                        .header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new SubmitAnswerRequest(q2Id, q2WrongOpt, true))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.markedForReview").value(true));

        // 6. Submit attempt: 5 marks - 1 negative mark = 4.00 marks (below passingMarks 5 -> FAIL)
        mockMvc.perform(post("/api/v1/attempts/" + attemptId + "/submit")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.obtainedMarks").value(4.0))
                .andExpect(jsonPath("$.data.correctCount").value(1))
                .andExpect(jsonPath("$.data.incorrectCount").value(1))
                .andExpect(jsonPath("$.data.passed").value(false));

        // Duplicate submit rejected
        mockMvc.perform(post("/api/v1/attempts/" + attemptId + "/submit")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isBadRequest());

        // 7. Student dashboard & analytics
        mockMvc.perform(get("/api/v1/student/dashboard")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.completedAttempts").value(1));

        mockMvc.perform(get("/api/v1/student/analytics")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.completedQuizzesCount").value(1));

        // 8. Faculty dashboard, monitoring, analytics, CSV export
        mockMvc.perform(get("/api/v1/faculty/dashboard")
                        .header("Authorization", "Bearer " + facultyToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.publishedQuizzes").value(1))
                .andExpect(jsonPath("$.data.totalStudentAttempts").value(1));

        mockMvc.perform(get("/api/v1/faculty/monitoring")
                        .header("Authorization", "Bearer " + facultyToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].submittedCount").value(1));

        mockMvc.perform(get("/api/v1/faculty/analytics")
                        .header("Authorization", "Bearer " + facultyToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalCompletedAttempts").value(1));

        mockMvc.perform(get("/api/v1/faculty/quizzes/" + quizId + "/results/export")
                        .header("Authorization", "Bearer " + facultyToken))
                .andExpect(status().isOk())
                .andExpect(content().contentType("text/csv"));

        // 9. Expired attempt auto-submission check
        MvcResult secondAttempt = mockMvc.perform(post("/api/v1/quizzes/" + quizId + "/attempts")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isCreated())
                .andReturn();
        Long attempt2Id = objectMapper.readTree(secondAttempt.getResponse().getContentAsString()).path("data").path("id").asLong();
        QuizAttempt a2 = attemptRepository.findById(attempt2Id).orElseThrow();
        a2.setExpiresAt(LocalDateTime.now().minusMinutes(1));
        attemptRepository.save(a2);

        mockMvc.perform(get("/api/v1/attempts/" + attempt2Id)
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("AUTO_SUBMITTED"));

        // Student cannot access faculty dashboard -> 403
        mockMvc.perform(get("/api/v1/faculty/dashboard")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isForbidden());
    }

    private Long findOptionId(JsonNode questions, Long questionId, String text) {
        for (JsonNode q : questions) {
            if (q.path("id").asLong() == questionId) {
                for (JsonNode o : q.path("options")) {
                    if (text.equals(o.path("optionText").asText())) {
                        return o.path("id").asLong();
                    }
                }
            }
        }
        throw new IllegalStateException("Option not found: " + text);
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
        String link = linkCaptor.getValue();
        String token = link.substring(link.indexOf("token=") + 6);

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
