package com.quizmanagement.repository;

import com.quizmanagement.entity.CollegeEmailDomain;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CollegeEmailDomainRepository extends JpaRepository<CollegeEmailDomain, Long> {
    Optional<CollegeEmailDomain> findByDomainIgnoreCase(String domain);

    boolean existsByDomainIgnoreCase(String domain);

    boolean existsByDomainIgnoreCaseAndActiveTrue(String domain);

    Page<CollegeEmailDomain> findByActive(boolean active, Pageable pageable);

    @Query("""
            SELECT d FROM CollegeEmailDomain d
            WHERE (:active IS NULL OR d.active = :active)
              AND (:search IS NULL OR LOWER(d.domain) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(d.collegeName) LIKE LOWER(CONCAT('%', :search, '%')))
            """)
    Page<CollegeEmailDomain> searchDomains(
            @Param("active") Boolean active,
            @Param("search") String search,
            Pageable pageable
    );
}
