package com.quizmanagement;

import com.quizmanagement.entity.*;
import com.quizmanagement.enums.AccountStatus;
import com.quizmanagement.enums.QuizStatus;
import com.quizmanagement.enums.RoleName;
import com.quizmanagement.repository.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class QuizManagementApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private QuizRepository quizRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void contextLoadsHealthEndpointAndSuperAdminBootstrap() throws Exception {
        mockMvc.perform(get("/api/v1/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.status").value("UP"));

        assertThat(roleRepository.findByRoleName(RoleName.STUDENT)).isPresent();
        assertThat(roleRepository.findByRoleName(RoleName.FACULTY)).isPresent();
        assertThat(roleRepository.findByRoleName(RoleName.SUPER_ADMIN)).isPresent();
        assertThat(userRepository.findByEmailIgnoreCase("superadmin@quizpro.edu")).isPresent();
    }

    @Test
    @Transactional
    void quizQuestionOptionRelationshipsPersistCleanly() {
        Role facultyRole = roleRepository.findByRoleName(RoleName.FACULTY).orElseThrow();
        User faculty = userRepository.save(User.builder()
                .fullName("Dr. Test Faculty")
                .email("faculty.rel@anits.edu.in")
                .passwordHash(passwordEncoder.encode("StrongPass@123"))
                .accountStatus(AccountStatus.ACTIVE)
                .emailVerified(true)
                .roles(Set.of(facultyRole))
                .build());

        Quiz quiz = Quiz.builder()
                .title("Data Structures Basics")
                .faculty(faculty)
                .durationMinutes(30)
                .totalMarks(5)
                .status(QuizStatus.DRAFT)
                .build();

        Question q = Question.builder()
                .quiz(quiz)
                .questionText("Which data structure follows LIFO?")
                .marks(5)
                .displayOrder(1)
                .build();

        q.getOptions().add(QuestionOption.builder().question(q).optionText("Queue").correct(false).displayOrder(1).build());
        q.getOptions().add(QuestionOption.builder().question(q).optionText("Stack").correct(true).displayOrder(2).build());
        quiz.getQuestions().add(q);

        Quiz saved = quizRepository.save(quiz);
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getQuestions()).hasSize(1);
        assertThat(saved.getQuestions().getFirst().getOptions()).hasSize(2);
    }
}
