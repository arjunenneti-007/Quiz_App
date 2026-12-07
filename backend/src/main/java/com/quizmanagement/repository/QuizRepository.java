package com.quizmanagement.repository;

import com.quizmanagement.entity.Quiz;
import com.quizmanagement.enums.QuizStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface QuizRepository extends JpaRepository<Quiz, Long> {
    Page<Quiz> findByFacultyId(Long facultyId, Pageable pageable);

    Page<Quiz> findByStatus(QuizStatus status, Pageable pageable);

    Page<Quiz> findByFacultyIdAndStatus(Long facultyId, QuizStatus status, Pageable pageable);

    List<Quiz> findByFacultyId(Long facultyId);

    @Query("""
            SELECT q FROM Quiz q
            WHERE q.status = 'PUBLISHED'
              AND (q.audienceDomain IS NULL OR LOWER(q.audienceDomain) = LOWER(:studentDomain))
              AND (:subject IS NULL OR LOWER(q.subject) = LOWER(:subject))
              AND (:search IS NULL OR LOWER(q.title) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(q.description) LIKE LOWER(CONCAT('%', :search, '%')))
            """)
    Page<Quiz> searchPublishedForStudent(
            @Param("studentDomain") String studentDomain,
            @Param("subject") String subject,
            @Param("search") String search,
            Pageable pageable
    );

    @Query("""
            SELECT q FROM Quiz q
            WHERE q.faculty.id = :facultyId
              AND (:status IS NULL OR q.status = :status)
              AND (:subject IS NULL OR LOWER(q.subject) = LOWER(:subject))
              AND (:search IS NULL OR LOWER(q.title) LIKE LOWER(CONCAT('%', :search, '%')))
            """)
    Page<Quiz> searchByFaculty(
            @Param("facultyId") Long facultyId,
            @Param("status") QuizStatus status,
            @Param("subject") String subject,
            @Param("search") String search,
            Pageable pageable
    );
}
