package com.quizmanagement.repository;

import com.quizmanagement.entity.AttemptAnswer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AttemptAnswerRepository extends JpaRepository<AttemptAnswer, Long> {
    List<AttemptAnswer> findByAttemptId(Long attemptId);

    Optional<AttemptAnswer> findByAttemptIdAndQuestionId(Long attemptId, Long questionId);

    @Query("""
            SELECT aa FROM AttemptAnswer aa
            WHERE aa.needsManualGrading = true
              AND aa.attempt.status <> 'IN_PROGRESS'
              AND aa.attempt.quiz.faculty.id = :facultyId
            ORDER BY aa.attempt.submittedAt DESC
            """)
    List<AttemptAnswer> findPendingManualGradingByFacultyId(@Param("facultyId") Long facultyId);
}
