package com.financeapp.service;

import com.financeapp.dto.DTOs.*;
import com.financeapp.entity.Income;
import com.financeapp.entity.User;
import com.financeapp.exception.AppException;
import com.financeapp.repository.IncomeRepository;
import com.financeapp.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Service
public class IncomeService {

    private final IncomeRepository incomeRepository;
    private final UserRepository userRepository;

    public IncomeService(IncomeRepository incomeRepository, UserRepository userRepository) {
        this.incomeRepository = incomeRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public IncomeDTO addIncome(Long userId, IncomeRequest request) {
        User user = getUser(userId);
        Income income = Income.builder()
                .user(user)
                .source(request.getSource())
                .amount(request.getAmount())
                .date(request.getDate())
                .notes(request.getNotes())
                .build();
        return toDTO(incomeRepository.save(income));
    }

    @Transactional
    public IncomeDTO updateIncome(Long userId, Long incomeId, IncomeRequest request) {
        Income income = incomeRepository.findById(incomeId)
                .orElseThrow(() -> new AppException("Income not found", 404));
        if (!income.getUser().getId().equals(userId)) throw new AppException("Unauthorized", 403);
        income.setSource(request.getSource());
        income.setAmount(request.getAmount());
        income.setDate(request.getDate());
        income.setNotes(request.getNotes());
        return toDTO(incomeRepository.save(income));
    }

    @Transactional
    public void deleteIncome(Long userId, Long incomeId) {
        Income income = incomeRepository.findById(incomeId)
                .orElseThrow(() -> new AppException("Income not found", 404));
        if (!income.getUser().getId().equals(userId)) throw new AppException("Unauthorized", 403);
        incomeRepository.delete(income);
    }

    public List<IncomeDTO> getAllIncome(Long userId) {
        return incomeRepository.findByUserIdOrderByDateDesc(userId)
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    public List<IncomeDTO> getIncomeByMonth(Long userId, int month, int year) {
        return incomeRepository.findByUserIdAndMonthAndYear(userId, month, year)
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    public List<MonthlySummary> getMonthlySummary(Long userId) {
        return incomeRepository.getMonthlyIncomeSummary(userId).stream()
                .map(row -> new MonthlySummary(
                        Month.of((Integer) row[0]).getDisplayName(TextStyle.SHORT, Locale.ENGLISH),
                        (Integer) row[1],
                        (BigDecimal) row[2],
                        BigDecimal.ZERO,
                        BigDecimal.ZERO
                ))
                .collect(Collectors.toList());
    }

    private User getUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new AppException("User not found", 404));
    }

    public IncomeDTO toDTO(Income i) {
        IncomeDTO dto = new IncomeDTO();
        dto.setId(i.getId());
        dto.setSource(i.getSource());
        dto.setAmount(i.getAmount());
        dto.setDate(i.getDate());
        dto.setNotes(i.getNotes());
        dto.setCreatedAt(i.getCreatedAt());
        return dto;
    }
}
