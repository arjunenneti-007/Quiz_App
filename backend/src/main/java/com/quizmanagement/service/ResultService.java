package com.quizmanagement.service;

import com.quizmanagement.dto.attempt.ResultDto;
import com.quizmanagement.dto.common.PagedResponse;
import com.quizmanagement.entity.Quiz;
import com.quizmanagement.entity.Result;
import com.quizmanagement.enums.RoleName;
import com.quizmanagement.exception.ForbiddenException;
import com.quizmanagement.exception.ResourceNotFoundException;
import com.quizmanagement.mapper.EntityMapper;
import com.quizmanagement.repository.ResultRepository;
import com.quizmanagement.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ResultService {

    private final ResultRepository resultRepository;
    private final EntityMapper mapper;

    @Transactional(readOnly = true)
    public ResultDto getResultByAttemptId(Long attemptId, CustomUserDetails currentUser) {
        Result result = resultRepository.findByAttemptId(attemptId)
                .orElseThrow(() -> new ResourceNotFoundException("Result not found for attempt " + attemptId));

        boolean isAdmin = currentUser.getRoleNames().contains(RoleName.SUPER_ADMIN);
        boolean isQuizFaculty = currentUser.getRoleNames().contains(RoleName.FACULTY)
                && result.getAttempt().getQuiz().getFaculty().getId().equals(currentUser.getId());
        boolean isOwnerStudent = result.getAttempt().getStudent().getId().equals(currentUser.getId());

        if (!isAdmin && !isQuizFaculty && !isOwnerStudent) {
            throw new ForbiddenException("You do not have permission to view this result");
        }

        if (isAdmin || isQuizFaculty) {
            return mapper.toResultDto(result, true);
        }

        Quiz quiz = result.getAttempt().getQuiz();
        boolean released = mapper.isResultVisibleToStudent(quiz);
        if (!released) {
            return maskedResult(result);
        }
        return mapper.toResultDto(result, true);
    }

    @Transactional(readOnly = true)
    public PagedResponse<ResultDto> listResults(CustomUserDetails currentUser, Pageable pageable) {
        Page<Result> page;
        if (currentUser.getRoleNames().contains(RoleName.SUPER_ADMIN)) {
            page = resultRepository.findAll(pageable);
            return PagedResponse.from(page.map(r -> mapper.toResultDto(r, true)));
        } else if (currentUser.getRoleNames().contains(RoleName.FACULTY)) {
            page = resultRepository.findAllByFacultyId(currentUser.getId(), pageable);
            return PagedResponse.from(page.map(r -> mapper.toResultDto(r, true)));
        } else {
            page = resultRepository.findAllByStudentId(currentUser.getId(), pageable);
            return PagedResponse.from(page.map(r -> {
                boolean released = mapper.isResultVisibleToStudent(r.getAttempt().getQuiz());
                return released ? mapper.toResultDto(r, true) : maskedResult(r);
            }));
        }
    }

    private ResultDto maskedResult(Result r) {
        Quiz quiz = r.getAttempt().getQuiz();
        return new ResultDto(
                r.getId(),
                r.getAttempt().getId(),
                quiz.getId(),
                quiz.getTitle(),
                r.getAttempt().getStudent().getId(),
                r.getAttempt().getStudent().getFullName(),
                r.getAttempt().getStudent().getEmail(),
                null,
                null,
                null,
                r.getTotalMarks(),
                null,
                false,
                0,
                0,
                0,
                r.getAttempt().getTimeTakenSeconds(),
                false,
                r.isPendingManualGrading(),
                r.getEvaluationStatus(),
                r.getCalculatedAt()
        );
    }
}
