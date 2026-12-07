package com.quizmanagement.service;

import com.quizmanagement.dto.common.PagedResponse;
import com.quizmanagement.dto.quiz.CreateQuestionBankItemRequest;
import com.quizmanagement.dto.quiz.CreateQuestionRequest;
import com.quizmanagement.dto.quiz.QuestionBankItemDto;
import com.quizmanagement.dto.quiz.QuestionDto;
import com.quizmanagement.entity.*;
import com.quizmanagement.enums.QuestionType;
import com.quizmanagement.enums.RoleName;
import com.quizmanagement.exception.BadRequestException;
import com.quizmanagement.exception.ForbiddenException;
import com.quizmanagement.exception.ResourceNotFoundException;
import com.quizmanagement.mapper.EntityMapper;
import com.quizmanagement.repository.QuestionBankItemRepository;
import com.quizmanagement.repository.QuizRepository;
import com.quizmanagement.repository.UserRepository;
import com.quizmanagement.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class QuestionBankService {

    private final QuestionBankItemRepository bankRepository;
    private final QuizRepository quizRepository;
    private final UserRepository userRepository;
    private final QuizService quizService;
    private final EntityMapper mapper;

    @Transactional(readOnly = true)
    public PagedResponse<QuestionBankItemDto> listMyBankItems(
            CustomUserDetails currentUser,
            String subject,
            String search,
            Pageable pageable
    ) {
        String normSubject = (subject != null && !subject.isBlank()) ? subject.trim() : null;
        String normSearch = (search != null && !search.isBlank()) ? search.trim() : null;
        Page<QuestionBankItemDto> page = bankRepository
                .searchByFaculty(currentUser.getId(), normSubject, normSearch, pageable)
                .map(mapper::toQuestionBankItemDto);
        return PagedResponse.from(page);
    }

    @Transactional
    public QuestionBankItemDto createBankItem(CreateQuestionBankItemRequest request, CustomUserDetails currentUser) {
        long correctCount = request.options().stream().filter(CreateQuestionRequest.OptionInput::isCorrect).count();
        if (correctCount == 0) {
            throw new BadRequestException("At least one option must be marked as correct");
        }
        User faculty = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Faculty user not found"));

        QuestionBankItem item = QuestionBankItem.builder()
                .faculty(faculty)
                .subject(request.subject() != null && !request.subject().isBlank() ? request.subject().trim() : null)
                .questionText(request.questionText().trim())
                .questionType(request.questionType() != null ? request.questionType() : QuestionType.MCQ)
                .marks(request.marks())
                .explanation(request.explanation())
                .build();

        for (CreateQuestionRequest.OptionInput opt : request.options()) {
            item.getOptions().add(QuestionBankOption.builder()
                    .bankItem(item)
                    .optionText(opt.optionText().trim())
                    .correct(opt.isCorrect())
                    .displayOrder(opt.displayOrder())
                    .build());
        }

        return mapper.toQuestionBankItemDto(bankRepository.save(item));
    }

    @Transactional
    public void deleteBankItem(Long itemId, CustomUserDetails currentUser) {
        QuestionBankItem item = bankRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Question bank item not found"));
        if (!currentUser.getRoleNames().contains(RoleName.SUPER_ADMIN)
                && !item.getFaculty().getId().equals(currentUser.getId())) {
            throw new ForbiddenException("You do not have permission to delete this question bank item");
        }
        bankRepository.delete(item);
    }

    @Transactional
    public QuestionDto importToQuiz(Long itemId, Long quizId, CustomUserDetails currentUser) {
        QuestionBankItem item = bankRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Question bank item not found"));
        if (!currentUser.getRoleNames().contains(RoleName.SUPER_ADMIN)
                && !item.getFaculty().getId().equals(currentUser.getId())) {
            throw new ForbiddenException("You do not have permission to use this question bank item");
        }
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz not found"));

        List<CreateQuestionRequest.OptionInput> options = item.getOptions().stream()
                .map(o -> new CreateQuestionRequest.OptionInput(o.getOptionText(), o.isCorrect(), o.getDisplayOrder()))
                .toList();

        return quizService.addQuestion(quiz.getId(), new CreateQuestionRequest(
                item.getQuestionText(),
                item.getQuestionType(),
                item.getMarks(),
                item.getExplanation(),
                quiz.getQuestions().size() + 1,
                options
        ), currentUser);
    }
}
