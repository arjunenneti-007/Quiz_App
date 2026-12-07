package com.quizmanagement.repository;

import com.quizmanagement.entity.EmailVerificationToken;
import com.quizmanagement.enums.TokenPurpose;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface EmailVerificationTokenRepository extends JpaRepository<EmailVerificationToken, Long> {

    Optional<EmailVerificationToken> findTopByUserIdAndPurposeAndInvalidatedFalseOrderByCreatedAtDesc(
            Long userId, TokenPurpose purpose);

    Optional<EmailVerificationToken> findByTokenHashAndPurposeAndInvalidatedFalse(
            String tokenHash, TokenPurpose purpose);

    @Modifying
    @Query("UPDATE EmailVerificationToken t SET t.invalidated = true WHERE t.user.id = :userId AND t.purpose = :purpose AND t.invalidated = false")
    int invalidateActiveTokens(@Param("userId") Long userId, @Param("purpose") TokenPurpose purpose);
}
