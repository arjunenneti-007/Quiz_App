package com.quizmanagement.repository;

import com.quizmanagement.entity.QuizAttempt;
import com.quizmanagement.enums.AttemptStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface QuizAttemptRepository extends JpaRepository<QuizAttempt, Long> {
    long countByQuizIdAndStudentId(Long quizId, Long studentId);

    Optional<QuizAttempt> findFirstByQuizIdAndStudentIdAndStatusOrderByAttemptNumberDesc(
            Long quizId, Long studentId, AttemptStatus status
    );

    List<QuizAttempt> findByQuizIdAndStudentIdOrderByAttemptNumberDesc(Long quizId, Long studentId);

    Page<QuizAttempt> findByStudentIdOrderByStartedAtDesc(Long studentId, Pageable pageable);

    List<QuizAttempt> findByStudentIdOrderByStartedAtDesc(Long studentId);

    Page<QuizAttempt> findByQuizId(Long quizId, Pageable pageable);

    List<QuizAttempt> findByQuizId(Long quizId);

    @Query("SELECT a FROM QuizAttempt a WHERE a.quiz.faculty.id = :facultyId ORDER BY a.startedAt DESC")
    Page<QuizAttempt> findAllByFacultyId(@Param("facultyId") Long facultyId, Pageable pageable);

    @Query("""
            SELECT a FROM QuizAttempt a
            WHERE a.quiz.faculty.id = :facultyId
              AND (:quizId IS NULL OR a.quiz.id = :quizId)
              AND (:status IS NULL OR a.status = :status)
            ORDER BY a.startedAt DESC
            """)
    Page<QuizAttempt> searchByFaculty(
            @Param("facultyId") Long facultyId,
            @Param("quizId") Long quizId,
            @Param("status") AttemptStatus status,
            Pageable pageable
    );

    long countByQuizId(Long quizId);

    long countByQuizIdAndStatus(Long quizId, AttemptStatus status);
}
