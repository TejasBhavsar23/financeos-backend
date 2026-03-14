package com.financeapp.service;

import com.financeapp.dto.DTOs.*;
import com.financeapp.entity.Expense;
import com.financeapp.entity.User;
import com.financeapp.exception.AppException;
import com.financeapp.repository.ExpenseRepository;
import com.financeapp.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Service
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final UserRepository userRepository;

    public ExpenseService(ExpenseRepository expenseRepository, UserRepository userRepository) {
        this.expenseRepository = expenseRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public ExpenseDTO addExpense(Long userId, ExpenseRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException("User not found", 404));
        Expense expense = Expense.builder()
                .user(user)
                .category(request.getCategory())
                .amount(request.getAmount())
                .date(request.getDate())
                .description(request.getDescription())
                .build();
        return toDTO(expenseRepository.save(expense));
    }

    @Transactional
    public ExpenseDTO updateExpense(Long userId, Long expenseId, ExpenseRequest request) {
        Expense expense = expenseRepository.findById(expenseId)
                .orElseThrow(() -> new AppException("Expense not found", 404));
        if (!expense.getUser().getId().equals(userId)) throw new AppException("Unauthorized", 403);
        expense.setCategory(request.getCategory());
        expense.setAmount(request.getAmount());
        expense.setDate(request.getDate());
        expense.setDescription(request.getDescription());
        return toDTO(expenseRepository.save(expense));
    }

    @Transactional
    public void deleteExpense(Long userId, Long expenseId) {
        Expense expense = expenseRepository.findById(expenseId)
                .orElseThrow(() -> new AppException("Expense not found", 404));
        if (!expense.getUser().getId().equals(userId)) throw new AppException("Unauthorized", 403);
        expenseRepository.delete(expense);
    }

    public List<ExpenseDTO> getAllExpenses(Long userId) {
        return expenseRepository.findByUserIdOrderByDateDesc(userId)
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    public List<ExpenseDTO> getExpensesByMonth(Long userId, int month, int year) {
        return expenseRepository.findByUserIdAndMonthAndYear(userId, month, year)
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    public List<ExpenseDTO> getExpensesByCategory(Long userId, Expense.ExpenseCategory category) {
        return expenseRepository.findByUserIdAndCategoryOrderByDateDesc(userId, category)
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    public List<ExpenseDTO> getExpensesByDateRange(Long userId, LocalDate start, LocalDate end) {
        return expenseRepository.findByUserIdAndDateBetweenOrderByDateDesc(userId, start, end)
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    public List<MonthlySummary> getMonthlySummary(Long userId) {
        return expenseRepository.getMonthlyExpenseSummary(userId).stream()
                .map(row -> new MonthlySummary(
                        Month.of((Integer) row[0]).getDisplayName(TextStyle.SHORT, Locale.ENGLISH),
                        (Integer) row[1],
                        BigDecimal.ZERO,
                        (BigDecimal) row[2],
                        BigDecimal.ZERO
                ))
                .collect(Collectors.toList());
    }

    public ExpenseDTO toDTO(Expense e) {
        ExpenseDTO dto = new ExpenseDTO();
        dto.setId(e.getId());
        dto.setCategory(e.getCategory());
        dto.setAmount(e.getAmount());
        dto.setDate(e.getDate());
        dto.setDescription(e.getDescription());
        dto.setCreatedAt(e.getCreatedAt());
        return dto;
    }
}
