package com.financeapp.repository;

import com.financeapp.entity.Goal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GoalRepository extends JpaRepository<Goal, Long> {
    List<Goal> findByUserIdOrderByDeadlineAsc(Long userId);
    List<Goal> findByUserIdAndIsCompletedFalseOrderByDeadlineAsc(Long userId);
}
