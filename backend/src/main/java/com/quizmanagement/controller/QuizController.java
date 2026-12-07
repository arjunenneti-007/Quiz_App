package com.quizmanagement.controller;

import com.quizmanagement.dto.common.ApiResponse;
import com.quizmanagement.dto.common.PagedResponse;
import com.quizmanagement.dto.quiz.*;
import com.quizmanagement.enums.QuizStatus;
import com.quizmanagement.security.CustomUserDetails;
import com.quizmanagement.service.QuizService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class QuizController {

    private final QuizService quizService;

    @GetMapping("/quizzes")
    public ApiResponse<PagedResponse<QuizSummaryDto>> listQuizzes(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @RequestParam(required = false) QuizStatus status,
            @RequestParam(required = false) String subject,
            @RequestParam(required = false) String search,
            @PageableDefault(size = 12, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ApiResponse.ok("Quizzes fetched", quizService.listQuizzes(currentUser, status, subject, search, pageable));
    }

    @PostMapping("/quizzes")
    @PreAuthorize("hasAnyRole('FACULTY', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<QuizDetailDto>> createQuiz(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @Valid @RequestBody CreateQuizRequest request
    ) {
        QuizDetailDto created = quizService.createQuiz(request, currentUser);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Quiz created", created));
    }

    @GetMapping("/quizzes/{id}")
    public ApiResponse<QuizDetailDto> getQuiz(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails currentUser
    ) {
        return ApiResponse.ok("Quiz fetched", quizService.getQuizById(id, currentUser));
    }

    @PutMapping("/quizzes/{id}")
    @PreAuthorize("hasAnyRole('FACULTY', 'SUPER_ADMIN')")
    public ApiResponse<QuizDetailDto> updateQuiz(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @Valid @RequestBody UpdateQuizRequest request
    ) {
        return ApiResponse.ok("Quiz updated", quizService.updateQuiz(id, request, currentUser));
    }

    @PostMapping("/quizzes/{id}/publish")
    @PreAuthorize("hasAnyRole('FACULTY', 'SUPER_ADMIN')")
    public ApiResponse<QuizDetailDto> publishQuiz(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails currentUser
    ) {
        return ApiResponse.ok("Quiz published", quizService.publishQuiz(id, currentUser));
    }

    @PostMapping("/quizzes/{id}/archive")
    @PreAuthorize("hasAnyRole('FACULTY', 'SUPER_ADMIN')")
    public ApiResponse<QuizDetailDto> archiveQuiz(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails currentUser
    ) {
        return ApiResponse.ok("Quiz archived", quizService.archiveQuiz(id, currentUser));
    }

    @PostMapping("/quizzes/{id}/duplicate")
    @PreAuthorize("hasAnyRole('FACULTY', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<QuizDetailDto>> duplicateQuiz(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails currentUser
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Quiz duplicated", quizService.duplicateQuiz(id, currentUser)));
    }

    @PostMapping("/quizzes/{id}/release-results")
    @PreAuthorize("hasAnyRole('FACULTY', 'SUPER_ADMIN')")
    public ApiResponse<QuizDetailDto> releaseResults(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails currentUser
    ) {
        return ApiResponse.ok("Results released", quizService.releaseResults(id, currentUser));
    }

    @DeleteMapping("/quizzes/{id}")
    @PreAuthorize("hasAnyRole('FACULTY', 'SUPER_ADMIN')")
    public ApiResponse<Void> deleteQuiz(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails currentUser
    ) {
        quizService.deleteQuiz(id, currentUser);
        return ApiResponse.ok("Quiz deleted or archived");
    }

    @PostMapping("/quizzes/{quizId}/questions")
    @PreAuthorize("hasAnyRole('FACULTY', 'SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<QuestionDto>> addQuestion(
            @PathVariable Long quizId,
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @Valid @RequestBody CreateQuestionRequest request
    ) {
        QuestionDto created = quizService.addQuestion(quizId, request, currentUser);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Question added", created));
    }

    @PutMapping("/quizzes/{quizId}/questions/reorder")
    @PreAuthorize("hasAnyRole('FACULTY', 'SUPER_ADMIN')")
    public ApiResponse<List<QuestionDto>> reorderQuestions(
            @PathVariable Long quizId,
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @Valid @RequestBody ReorderQuestionsRequest request
    ) {
        return ApiResponse.ok("Questions reordered", quizService.reorderQuestions(quizId, request, currentUser));
    }

    @PutMapping("/questions/{id}")
    @PreAuthorize("hasAnyRole('FACULTY', 'SUPER_ADMIN')")
    public ApiResponse<QuestionDto> updateQuestion(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @Valid @RequestBody UpdateQuestionRequest request
    ) {
        return ApiResponse.ok("Question updated", quizService.updateQuestion(id, request, currentUser));
    }

    @DeleteMapping("/questions/{id}")
    @PreAuthorize("hasAnyRole('FACULTY', 'SUPER_ADMIN')")
    public ApiResponse<Void> deleteQuestion(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails currentUser
    ) {
        quizService.deleteQuestion(id, currentUser);
        return ApiResponse.ok("Question deleted");
    }
}
