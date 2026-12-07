package com.quizmanagement.repository;

import com.quizmanagement.entity.Certificate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CertificateRepository extends JpaRepository<Certificate, Long> {
    Optional<Certificate> findByCertificateUid(String certificateUid);

    Optional<Certificate> findByAttemptId(Long attemptId);

    List<Certificate> findByStudentIdOrderByIssuedAtDesc(Long studentId);
}
