package com.financeapp.service;

import com.financeapp.dto.DTOs.*;
import com.financeapp.entity.Budget;
import com.financeapp.entity.Expense;
import com.financeapp.entity.User;
import com.financeapp.exception.AppException;
import com.financeapp.repository.BudgetRepository;
import com.financeapp.repository.ExpenseRepository;
import com.financeapp.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class BudgetService {

    private final BudgetRepository budgetRepository;
    private final ExpenseRepository expenseRepository;
    private final UserRepository userRepository;

    public BudgetService(BudgetRepository budgetRepository,
                         ExpenseRepository expenseRepository,
                         UserRepository userRepository) {
        this.budgetRepository = budgetRepository;
        this.expenseRepository = expenseRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public BudgetDTO createOrUpdateBudget(Long userId, BudgetRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException("User not found", 404));

        Budget budget = budgetRepository
                .findByUserIdAndCategoryAndMonthAndYear(userId, request.getCategory(), request.getMonth(), request.getYear())
                .orElseGet(() -> {
                    Budget b = new Budget();
                    b.setUser(user);
                    return b;
                });

        budget.setCategory(request.getCategory());
        budget.setMonthlyLimit(request.getMonthlyLimit());
        budget.setMonth(request.getMonth());
        budget.setYear(request.getYear());

        return toDTO(budgetRepository.save(budget), userId);
    }

    @Transactional
    public void deleteBudget(Long userId, Long budgetId) {
        Budget budget = budgetRepository.findById(budgetId)
                .orElseThrow(() -> new AppException("Budget not found", 404));
        if (!budget.getUser().getId().equals(userId)) throw new AppException("Unauthorized", 403);
        budgetRepository.delete(budget);
    }

    public List<BudgetDTO> getBudgetsByMonth(Long userId, int month, int year) {
        return budgetRepository.findByUserIdAndMonthAndYear(userId, month, year)
                .stream().map(b -> toDTO(b, userId)).collect(Collectors.toList());
    }

    public List<BudgetDTO> getAllBudgets(Long userId) {
        return budgetRepository.findByUserId(userId)
                .stream().map(b -> toDTO(b, userId)).collect(Collectors.toList());
    }

    private BudgetDTO toDTO(Budget b, Long userId) {
        BigDecimal spent = expenseRepository.sumByUserIdAndCategoryAndMonthAndYear(
                userId, b.getCategory(), b.getMonth(), b.getYear());
        if (spent == null) spent = BigDecimal.ZERO;

        BigDecimal remaining = b.getMonthlyLimit().subtract(spent);
        double pct = b.getMonthlyLimit().compareTo(BigDecimal.ZERO) > 0
                ? spent.divide(b.getMonthlyLimit(), 4, RoundingMode.HALF_UP).doubleValue() * 100 : 0;

        BudgetDTO dto = new BudgetDTO();
        dto.setId(b.getId());
        dto.setCategory(b.getCategory());
        dto.setMonthlyLimit(b.getMonthlyLimit());
        dto.setSpent(spent);
        dto.setRemaining(remaining);
        dto.setPercentageUsed(Math.min(pct, 100.0));
        dto.setMonth(b.getMonth());
        dto.setYear(b.getYear());
        dto.setIsExceeded(spent.compareTo(b.getMonthlyLimit()) > 0);
        return dto;
    }
}
