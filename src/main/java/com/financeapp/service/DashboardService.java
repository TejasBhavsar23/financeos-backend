package com.financeapp.service;

import com.financeapp.dto.DTOs.*;
import com.financeapp.repository.ExpenseRepository;
import com.financeapp.repository.IncomeRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    private final IncomeRepository incomeRepository;
    private final ExpenseRepository expenseRepository;
    private final BillService billService;
    private final GoalService goalService;

    public DashboardService(IncomeRepository incomeRepository,
                            ExpenseRepository expenseRepository,
                            BillService billService,
                            GoalService goalService) {
        this.incomeRepository = incomeRepository;
        this.expenseRepository = expenseRepository;
        this.billService = billService;
        this.goalService = goalService;
    }

    public DashboardSummary getDashboardSummary(Long userId) {
        LocalDate now = LocalDate.now();
        int month = now.getMonthValue();
        int year = now.getYear();

        BigDecimal totalIncome = incomeRepository.sumByUserIdAndMonthAndYear(userId, month, year);
        if (totalIncome == null) totalIncome = BigDecimal.ZERO;

        BigDecimal totalExpenses = expenseRepository.sumByUserIdAndMonthAndYear(userId, month, year);
        if (totalExpenses == null) totalExpenses = BigDecimal.ZERO;

        BigDecimal totalSavings = totalIncome.subtract(totalExpenses);

        List<CategoryExpense> categoryExpenses = buildCategoryExpenses(userId, month, year, totalExpenses);
        List<MonthlySummary> monthlySummary = buildMonthlySummary(userId);
        List<BillDTO> upcomingBills = billService.getUpcomingBills(userId, 30);
        List<GoalDTO> activeGoals = goalService.getActiveGoals(userId);

        DashboardSummary summary = new DashboardSummary();
        summary.setTotalIncomeThisMonth(totalIncome);
        summary.setTotalExpensesThisMonth(totalExpenses);
        summary.setTotalSavingsThisMonth(totalSavings);
        summary.setRemainingBalance(totalSavings);
        summary.setExpenseByCategory(categoryExpenses);
        summary.setMonthlySummary(monthlySummary);
        summary.setUpcomingBills(upcomingBills);
        summary.setActiveGoals(activeGoals);
        return summary;
    }

    private List<CategoryExpense> buildCategoryExpenses(Long userId, int month, int year, BigDecimal total) {
        List<Object[]> rows = expenseRepository.sumByUserIdAndMonthGroupByCategory(userId, month, year);
        return rows.stream().map(row -> {
            String category = row[0].toString();
            BigDecimal amount = (BigDecimal) row[1];
            double pct = total.compareTo(BigDecimal.ZERO) > 0
                    ? amount.divide(total, 4, RoundingMode.HALF_UP).doubleValue() * 100 : 0;
            return new CategoryExpense(category, amount, pct);
        }).collect(Collectors.toList());
    }

    private List<MonthlySummary> buildMonthlySummary(Long userId) {
        List<Object[]> incomeRows = incomeRepository.getMonthlyIncomeSummary(userId);
        List<Object[]> expenseRows = expenseRepository.getMonthlyExpenseSummary(userId);

        List<MonthlySummary> result = new ArrayList<>();
        LocalDate now = LocalDate.now();
        for (int i = 11; i >= 0; i--) {
            LocalDate d = now.minusMonths(i);
            int m = d.getMonthValue();
            int y = d.getYear();
            BigDecimal inc = findMonthValue(incomeRows, m, y);
            BigDecimal exp = findMonthValue(expenseRows, m, y);
            String monthName = Month.of(m).getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
            result.add(new MonthlySummary(monthName, y, inc, exp, inc.subtract(exp)));
        }
        return result;
    }

    private BigDecimal findMonthValue(List<Object[]> rows, int month, int year) {
        return rows.stream()
                .filter(r -> ((Integer) r[0]) == month && ((Integer) r[1]) == year)
                .map(r -> (BigDecimal) r[2])
                .findFirst()
                .orElse(BigDecimal.ZERO);
    }
}
