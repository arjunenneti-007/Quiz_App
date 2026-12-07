package com.quizmanagement.repository;

import com.quizmanagement.entity.Result;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ResultRepository extends JpaRepository<Result, Long> {
    Optional<Result> findByAttemptId(Long attemptId);

    @Query("SELECT r FROM Result r JOIN r.attempt a WHERE a.student.id = :studentId ORDER BY r.calculatedAt DESC")
    Page<Result> findAllByStudentId(@Param("studentId") Long studentId, Pageable pageable);

    @Query("SELECT r FROM Result r JOIN r.attempt a WHERE a.student.id = :studentId ORDER BY r.calculatedAt ASC")
    List<Result> findAllByStudentIdOrderByCalculatedAtAsc(@Param("studentId") Long studentId);

    @Query("SELECT r FROM Result r JOIN r.attempt a WHERE a.quiz.faculty.id = :facultyId ORDER BY r.calculatedAt DESC")
    Page<Result> findAllByFacultyId(@Param("facultyId") Long facultyId, Pageable pageable);

    @Query("SELECT r FROM Result r JOIN r.attempt a WHERE a.quiz.faculty.id = :facultyId ORDER BY r.calculatedAt DESC")
    List<Result> findAllByFacultyIdList(@Param("facultyId") Long facultyId);

    @Query("SELECT r FROM Result r JOIN r.attempt a WHERE a.quiz.id = :quizId ORDER BY r.calculatedAt DESC")
    List<Result> findAllByQuizId(@Param("quizId") Long quizId);
}
