package com.quizmanagement.repository;

import com.quizmanagement.entity.GradingAuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GradingAuditLogRepository extends JpaRepository<GradingAuditLog, Long> {
    List<GradingAuditLog> findByAttemptAnswerIdOrderByCreatedAtDesc(Long attemptAnswerId);
}
