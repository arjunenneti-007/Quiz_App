package com.quizmanagement.repository;

import com.quizmanagement.entity.User;
import com.quizmanagement.enums.AccountStatus;
import com.quizmanagement.enums.RoleName;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    @Query("SELECT DISTINCT u FROM User u JOIN u.roles r WHERE r.roleName = :roleName")
    Page<User> findAllByRole(@Param("roleName") RoleName roleName, Pageable pageable);

    @Query("""
            SELECT DISTINCT u FROM User u JOIN u.roles r
            WHERE (:roleName IS NULL OR r.roleName = :roleName)
              AND (:status IS NULL OR u.accountStatus = :status)
              AND (:search IS NULL OR LOWER(u.fullName) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%')))
            """)
    Page<User> searchUsers(
            @Param("roleName") RoleName roleName,
            @Param("status") AccountStatus status,
            @Param("search") String search,
            Pageable pageable
    );

    @Query("SELECT COUNT(DISTINCT u) FROM User u JOIN u.roles r WHERE r.roleName = :roleName")
    long countByRoleName(@Param("roleName") RoleName roleName);

    @Query("SELECT COUNT(DISTINCT u) FROM User u JOIN u.roles r WHERE r.roleName = :roleName AND u.accountStatus = :status")
    long countByRoleNameAndAccountStatus(@Param("roleName") RoleName roleName, @Param("status") AccountStatus status);

    @Query("SELECT COUNT(u) FROM User u WHERE LOWER(u.email) LIKE LOWER(CONCAT('%@', :domain))")
    long countByEmailDomain(@Param("domain") String domain);
}
