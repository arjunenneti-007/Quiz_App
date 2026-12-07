package com.quizmanagement.repository;

import com.quizmanagement.entity.CertificateTemplate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CertificateTemplateRepository extends JpaRepository<CertificateTemplate, Long> {
    Optional<CertificateTemplate> findFirstByActiveTrueOrderByIdAsc();
}
