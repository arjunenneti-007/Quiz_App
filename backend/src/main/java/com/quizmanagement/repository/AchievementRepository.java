package com.quizmanagement.repository;

import com.quizmanagement.entity.Achievement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AchievementRepository extends JpaRepository<Achievement, Long> {
    List<Achievement> findByStudentIdOrderByEarnedAtDesc(Long studentId);

    boolean existsByStudentIdAndCode(Long studentId, String code);
}
