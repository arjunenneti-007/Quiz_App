package com.quizmanagement.controller;

import com.quizmanagement.dto.common.ApiResponse;
import com.quizmanagement.dto.common.PagedResponse;
import com.quizmanagement.dto.quiz.CreateQuestionBankItemRequest;
import com.quizmanagement.dto.quiz.QuestionBankItemDto;
import com.quizmanagement.dto.quiz.QuestionDto;
import com.quizmanagement.security.CustomUserDetails;
import com.quizmanagement.service.QuestionBankService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/faculty/question-bank")
@PreAuthorize("hasAnyRole('FACULTY', 'SUPER_ADMIN')")
@RequiredArgsConstructor
public class QuestionBankController {

    private final QuestionBankService bankService;

    @GetMapping
    public ApiResponse<PagedResponse<QuestionBankItemDto>> list(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @RequestParam(required = false) String subject,
            @RequestParam(required = false) String search,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        return ApiResponse.ok("Question bank fetched", bankService.listMyBankItems(currentUser, subject, search, pageable));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<QuestionBankItemDto>> create(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @Valid @RequestBody CreateQuestionBankItemRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Question bank item created", bankService.createBankItem(request, currentUser)));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails currentUser
    ) {
        bankService.deleteBankItem(id, currentUser);
        return ApiResponse.ok("Question bank item deleted");
    }

    @PostMapping("/{id}/import/{quizId}")
    public ResponseEntity<ApiResponse<QuestionDto>> importToQuiz(
            @PathVariable Long id,
            @PathVariable Long quizId,
            @AuthenticationPrincipal CustomUserDetails currentUser
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Question imported into quiz", bankService.importToQuiz(id, quizId, currentUser)));
    }
}
