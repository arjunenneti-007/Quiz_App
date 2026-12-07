package com.quizmanagement.repository;

import com.quizmanagement.entity.QuestionBankItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface QuestionBankItemRepository extends JpaRepository<QuestionBankItem, Long> {

    @Query("""
            SELECT q FROM QuestionBankItem q
            WHERE q.faculty.id = :facultyId
              AND (:subject IS NULL OR LOWER(q.subject) = LOWER(:subject))
              AND (:search IS NULL OR LOWER(q.questionText) LIKE LOWER(CONCAT('%', :search, '%')))
            """)
    Page<QuestionBankItem> searchByFaculty(
            @Param("facultyId") Long facultyId,
            @Param("subject") String subject,
            @Param("search") String search,
            Pageable pageable
    );
}
