package com.financeapp.service;

import com.financeapp.dto.DTOs.*;
import com.financeapp.entity.Goal;
import com.financeapp.entity.User;
import com.financeapp.exception.AppException;
import com.financeapp.repository.GoalRepository;
import com.financeapp.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class GoalService {

    private final GoalRepository goalRepository;
    private final UserRepository userRepository;

    public GoalService(GoalRepository goalRepository, UserRepository userRepository) {
        this.goalRepository = goalRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public GoalDTO createGoal(Long userId, GoalRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException("User not found", 404));
        Goal goal = Goal.builder()
                .user(user)
                .goalName(request.getGoalName())
                .targetAmount(request.getTargetAmount())
                .savedAmount(request.getSavedAmount() != null ? request.getSavedAmount() : BigDecimal.ZERO)
                .deadline(request.getDeadline())
                .description(request.getDescription())
                .isCompleted(false)
                .build();
        return toDTO(goalRepository.save(goal));
    }

    @Transactional
    public GoalDTO updateGoal(Long userId, Long goalId, GoalRequest request) {
        Goal goal = goalRepository.findById(goalId)
                .orElseThrow(() -> new AppException("Goal not found", 404));
        if (!goal.getUser().getId().equals(userId)) throw new AppException("Unauthorized", 403);
        goal.setGoalName(request.getGoalName());
        goal.setTargetAmount(request.getTargetAmount());
        if (request.getSavedAmount() != null) goal.setSavedAmount(request.getSavedAmount());
        goal.setDeadline(request.getDeadline());
        goal.setDescription(request.getDescription());
        goal.setIsCompleted(goal.getSavedAmount().compareTo(goal.getTargetAmount()) >= 0);
        return toDTO(goalRepository.save(goal));
    }

    @Transactional
    public GoalDTO addContribution(Long userId, Long goalId, BigDecimal amount) {
        Goal goal = goalRepository.findById(goalId)
                .orElseThrow(() -> new AppException("Goal not found", 404));
        if (!goal.getUser().getId().equals(userId)) throw new AppException("Unauthorized", 403);
        goal.setSavedAmount(goal.getSavedAmount().add(amount));
        if (goal.getSavedAmount().compareTo(goal.getTargetAmount()) >= 0) {
            goal.setIsCompleted(true);
        }
        return toDTO(goalRepository.save(goal));
    }

    @Transactional
    public void deleteGoal(Long userId, Long goalId) {
        Goal goal = goalRepository.findById(goalId)
                .orElseThrow(() -> new AppException("Goal not found", 404));
        if (!goal.getUser().getId().equals(userId)) throw new AppException("Unauthorized", 403);
        goalRepository.delete(goal);
    }

    public List<GoalDTO> getAllGoals(Long userId) {
        return goalRepository.findByUserIdOrderByDeadlineAsc(userId)
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    public List<GoalDTO> getActiveGoals(Long userId) {
        return goalRepository.findByUserIdAndIsCompletedFalseOrderByDeadlineAsc(userId)
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    public GoalDTO toDTO(Goal g) {
        double pct = g.getTargetAmount().compareTo(BigDecimal.ZERO) > 0
                ? g.getSavedAmount().divide(g.getTargetAmount(), 4, RoundingMode.HALF_UP).doubleValue() * 100 : 0;
        GoalDTO dto = new GoalDTO();
        dto.setId(g.getId());
        dto.setGoalName(g.getGoalName());
        dto.setTargetAmount(g.getTargetAmount());
        dto.setSavedAmount(g.getSavedAmount());
        dto.setDeadline(g.getDeadline());
        dto.setDescription(g.getDescription());
        dto.setIsCompleted(g.getIsCompleted());
        dto.setProgressPercentage(Math.min(pct, 100.0));
        dto.setCreatedAt(g.getCreatedAt());
        return dto;
    }
}
