package com.financeapp.dto;

import com.financeapp.entity.Bill;
import com.financeapp.entity.Expense;
import com.financeapp.entity.Income;
import com.financeapp.entity.User;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class DTOs {

    // ============================================================
    // AUTH DTOs
    // ============================================================
    public static class RegisterRequest {
        @NotBlank @Size(min = 3, max = 50)
        private String username;
        @NotBlank @Email
        private String email;
        @NotBlank @Size(min = 6, max = 100)
        private String password;
        @NotBlank @Size(max = 100)
        private String fullName;
        private String phone;

        public RegisterRequest() {}
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        public String getFullName() { return fullName; }
        public void setFullName(String fullName) { this.fullName = fullName; }
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
    }

    public static class LoginRequest {
        @NotBlank private String username;
        @NotBlank private String password;

        public LoginRequest() {}
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }

    public static class AuthResponse {
        private String accessToken;
        private String refreshToken;
        private String tokenType;
        private UserDTO user;

        public AuthResponse() {}
        public AuthResponse(String accessToken, String refreshToken, String tokenType, UserDTO user) {
            this.accessToken = accessToken;
            this.refreshToken = refreshToken;
            this.tokenType = tokenType;
            this.user = user;
        }
        public String getAccessToken() { return accessToken; }
        public void setAccessToken(String accessToken) { this.accessToken = accessToken; }
        public String getRefreshToken() { return refreshToken; }
        public void setRefreshToken(String refreshToken) { this.refreshToken = refreshToken; }
        public String getTokenType() { return tokenType; }
        public void setTokenType(String tokenType) { this.tokenType = tokenType; }
        public UserDTO getUser() { return user; }
        public void setUser(UserDTO user) { this.user = user; }
    }

    public static class RefreshTokenRequest {
        @NotBlank private String refreshToken;

        public RefreshTokenRequest() {}
        public String getRefreshToken() { return refreshToken; }
        public void setRefreshToken(String refreshToken) { this.refreshToken = refreshToken; }
    }

    // ============================================================
    // USER DTOs
    // ============================================================
    public static class UserDTO {
        private Long id;
        private String username;
        private String email;
        private String fullName;
        private String phone;
        private String profilePicture;
        private User.Role role;
        private String currency;
        private LocalDateTime createdAt;

        public UserDTO() {}
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getFullName() { return fullName; }
        public void setFullName(String fullName) { this.fullName = fullName; }
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
        public String getProfilePicture() { return profilePicture; }
        public void setProfilePicture(String profilePicture) { this.profilePicture = profilePicture; }
        public User.Role getRole() { return role; }
        public void setRole(User.Role role) { this.role = role; }
        public String getCurrency() { return currency; }
        public void setCurrency(String currency) { this.currency = currency; }
        public LocalDateTime getCreatedAt() { return createdAt; }
        public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    }

    public static class UpdateProfileRequest {
        @Size(max = 100) private String fullName;
        @Size(max = 20) private String phone;
        @Size(max = 10) private String currency;

        public UpdateProfileRequest() {}
        public String getFullName() { return fullName; }
        public void setFullName(String fullName) { this.fullName = fullName; }
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
        public String getCurrency() { return currency; }
        public void setCurrency(String currency) { this.currency = currency; }
    }

    public static class ChangePasswordRequest {
        @NotBlank private String currentPassword;
        @NotBlank @Size(min = 6) private String newPassword;

        public ChangePasswordRequest() {}
        public String getCurrentPassword() { return currentPassword; }
        public void setCurrentPassword(String currentPassword) { this.currentPassword = currentPassword; }
        public String getNewPassword() { return newPassword; }
        public void setNewPassword(String newPassword) { this.newPassword = newPassword; }
    }

    // ============================================================
    // INCOME DTOs
    // ============================================================
    public static class IncomeRequest {
        @NotNull private Income.IncomeSource source;
        @NotNull @DecimalMin("0.01") private BigDecimal amount;
        @NotNull private LocalDate date;
        private String notes;

        public IncomeRequest() {}
        public Income.IncomeSource getSource() { return source; }
        public void setSource(Income.IncomeSource source) { this.source = source; }
        public BigDecimal getAmount() { return amount; }
        public void setAmount(BigDecimal amount) { this.amount = amount; }
        public LocalDate getDate() { return date; }
        public void setDate(LocalDate date) { this.date = date; }
        public String getNotes() { return notes; }
        public void setNotes(String notes) { this.notes = notes; }
    }

    public static class IncomeDTO {
        private Long id;
        private Income.IncomeSource source;
        private BigDecimal amount;
        private LocalDate date;
        private String notes;
        private LocalDateTime createdAt;

        public IncomeDTO() {}
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public Income.IncomeSource getSource() { return source; }
        public void setSource(Income.IncomeSource source) { this.source = source; }
        public BigDecimal getAmount() { return amount; }
        public void setAmount(BigDecimal amount) { this.amount = amount; }
        public LocalDate getDate() { return date; }
        public void setDate(LocalDate date) { this.date = date; }
        public String getNotes() { return notes; }
        public void setNotes(String notes) { this.notes = notes; }
        public LocalDateTime getCreatedAt() { return createdAt; }
        public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    }

    // ============================================================
    // EXPENSE DTOs
    // ============================================================
    public static class ExpenseRequest {
        @NotNull private Expense.ExpenseCategory category;
        @NotNull @DecimalMin("0.01") private BigDecimal amount;
        @NotNull private LocalDate date;
        private String description;

        public ExpenseRequest() {}
        public Expense.ExpenseCategory getCategory() { return category; }
        public void setCategory(Expense.ExpenseCategory category) { this.category = category; }
        public BigDecimal getAmount() { return amount; }
        public void setAmount(BigDecimal amount) { this.amount = amount; }
        public LocalDate getDate() { return date; }
        public void setDate(LocalDate date) { this.date = date; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
    }

    public static class ExpenseDTO {
        private Long id;
        private Expense.ExpenseCategory category;
        private BigDecimal amount;
        private LocalDate date;
        private String description;
        private LocalDateTime createdAt;

        public ExpenseDTO() {}
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public Expense.ExpenseCategory getCategory() { return category; }
        public void setCategory(Expense.ExpenseCategory category) { this.category = category; }
        public BigDecimal getAmount() { return amount; }
        public void setAmount(BigDecimal amount) { this.amount = amount; }
        public LocalDate getDate() { return date; }
        public void setDate(LocalDate date) { this.date = date; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public LocalDateTime getCreatedAt() { return createdAt; }
        public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    }

    // ============================================================
    // BUDGET DTOs
    // ============================================================
    public static class BudgetRequest {
        @NotNull private Expense.ExpenseCategory category;
        @NotNull @DecimalMin("0.01") private BigDecimal monthlyLimit;
        @NotNull @Min(1) @Max(12) private Integer month;
        @NotNull private Integer year;

        public BudgetRequest() {}
        public Expense.ExpenseCategory getCategory() { return category; }
        public void setCategory(Expense.ExpenseCategory category) { this.category = category; }
        public BigDecimal getMonthlyLimit() { return monthlyLimit; }
        public void setMonthlyLimit(BigDecimal monthlyLimit) { this.monthlyLimit = monthlyLimit; }
        public Integer getMonth() { return month; }
        public void setMonth(Integer month) { this.month = month; }
        public Integer getYear() { return year; }
        public void setYear(Integer year) { this.year = year; }
    }

    public static class BudgetDTO {
        private Long id;
        private Expense.ExpenseCategory category;
        private BigDecimal monthlyLimit;
        private BigDecimal spent;
        private BigDecimal remaining;
        private Double percentageUsed;
        private Integer month;
        private Integer year;
        private Boolean isExceeded;

        public BudgetDTO() {}
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public Expense.ExpenseCategory getCategory() { return category; }
        public void setCategory(Expense.ExpenseCategory category) { this.category = category; }
        public BigDecimal getMonthlyLimit() { return monthlyLimit; }
        public void setMonthlyLimit(BigDecimal monthlyLimit) { this.monthlyLimit = monthlyLimit; }
        public BigDecimal getSpent() { return spent; }
        public void setSpent(BigDecimal spent) { this.spent = spent; }
        public BigDecimal getRemaining() { return remaining; }
        public void setRemaining(BigDecimal remaining) { this.remaining = remaining; }
        public Double getPercentageUsed() { return percentageUsed; }
        public void setPercentageUsed(Double percentageUsed) { this.percentageUsed = percentageUsed; }
        public Integer getMonth() { return month; }
        public void setMonth(Integer month) { this.month = month; }
        public Integer getYear() { return year; }
        public void setYear(Integer year) { this.year = year; }
        public Boolean getIsExceeded() { return isExceeded; }
        public void setIsExceeded(Boolean isExceeded) { this.isExceeded = isExceeded; }
    }

    // ============================================================
    // GOAL DTOs
    // ============================================================
    public static class GoalRequest {
        @NotBlank @Size(max = 100) private String goalName;
        @NotNull @DecimalMin("0.01") private BigDecimal targetAmount;
        @DecimalMin("0.00") private BigDecimal savedAmount;
        @NotNull private LocalDate deadline;
        private String description;

        public GoalRequest() {}
        public String getGoalName() { return goalName; }
        public void setGoalName(String goalName) { this.goalName = goalName; }
        public BigDecimal getTargetAmount() { return targetAmount; }
        public void setTargetAmount(BigDecimal targetAmount) { this.targetAmount = targetAmount; }
        public BigDecimal getSavedAmount() { return savedAmount; }
        public void setSavedAmount(BigDecimal savedAmount) { this.savedAmount = savedAmount; }
        public LocalDate getDeadline() { return deadline; }
        public void setDeadline(LocalDate deadline) { this.deadline = deadline; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
    }

    public static class GoalDTO {
        private Long id;
        private String goalName;
        private BigDecimal targetAmount;
        private BigDecimal savedAmount;
        private LocalDate deadline;
        private String description;
        private Boolean isCompleted;
        private Double progressPercentage;
        private LocalDateTime createdAt;

        public GoalDTO() {}
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getGoalName() { return goalName; }
        public void setGoalName(String goalName) { this.goalName = goalName; }
        public BigDecimal getTargetAmount() { return targetAmount; }
        public void setTargetAmount(BigDecimal targetAmount) { this.targetAmount = targetAmount; }
        public BigDecimal getSavedAmount() { return savedAmount; }
        public void setSavedAmount(BigDecimal savedAmount) { this.savedAmount = savedAmount; }
        public LocalDate getDeadline() { return deadline; }
        public void setDeadline(LocalDate deadline) { this.deadline = deadline; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public Boolean getIsCompleted() { return isCompleted; }
        public void setIsCompleted(Boolean isCompleted) { this.isCompleted = isCompleted; }
        public Double getProgressPercentage() { return progressPercentage; }
        public void setProgressPercentage(Double progressPercentage) { this.progressPercentage = progressPercentage; }
        public LocalDateTime getCreatedAt() { return createdAt; }
        public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    }

    // ============================================================
    // BILL DTOs
    // ============================================================
    public static class BillRequest {
        @NotBlank @Size(max = 100) private String billName;
        @NotNull @DecimalMin("0.01") private BigDecimal amount;
        @NotNull private LocalDate dueDate;
        private Boolean recurring;
        private Bill.RecurringType recurringType;
        private Bill.BillCategory category;
        private String notes;

        public BillRequest() {}
        public String getBillName() { return billName; }
        public void setBillName(String billName) { this.billName = billName; }
        public BigDecimal getAmount() { return amount; }
        public void setAmount(BigDecimal amount) { this.amount = amount; }
        public LocalDate getDueDate() { return dueDate; }
        public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
        public Boolean getRecurring() { return recurring; }
        public void setRecurring(Boolean recurring) { this.recurring = recurring; }
        public Bill.RecurringType getRecurringType() { return recurringType; }
        public void setRecurringType(Bill.RecurringType recurringType) { this.recurringType = recurringType; }
        public Bill.BillCategory getCategory() { return category; }
        public void setCategory(Bill.BillCategory category) { this.category = category; }
        public String getNotes() { return notes; }
        public void setNotes(String notes) { this.notes = notes; }
    }

    public static class BillDTO {
        private Long id;
        private String billName;
        private BigDecimal amount;
        private LocalDate dueDate;
        private Boolean recurring;
        private Bill.RecurringType recurringType;
        private Boolean isPaid;
        private Bill.BillCategory category;
        private String notes;
        private Boolean isOverdue;
        private Long daysUntilDue;

        public BillDTO() {}
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getBillName() { return billName; }
        public void setBillName(String billName) { this.billName = billName; }
        public BigDecimal getAmount() { return amount; }
        public void setAmount(BigDecimal amount) { this.amount = amount; }
        public LocalDate getDueDate() { return dueDate; }
        public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
        public Boolean getRecurring() { return recurring; }
        public void setRecurring(Boolean recurring) { this.recurring = recurring; }
        public Bill.RecurringType getRecurringType() { return recurringType; }
        public void setRecurringType(Bill.RecurringType recurringType) { this.recurringType = recurringType; }
        public Boolean getIsPaid() { return isPaid; }
        public void setIsPaid(Boolean isPaid) { this.isPaid = isPaid; }
        public Bill.BillCategory getCategory() { return category; }
        public void setCategory(Bill.BillCategory category) { this.category = category; }
        public String getNotes() { return notes; }
        public void setNotes(String notes) { this.notes = notes; }
        public Boolean getIsOverdue() { return isOverdue; }
        public void setIsOverdue(Boolean isOverdue) { this.isOverdue = isOverdue; }
        public Long getDaysUntilDue() { return daysUntilDue; }
        public void setDaysUntilDue(Long daysUntilDue) { this.daysUntilDue = daysUntilDue; }
    }

    // ============================================================
    // DASHBOARD DTOs
    // ============================================================
    public static class DashboardSummary {
        private BigDecimal totalIncomeThisMonth;
        private BigDecimal totalExpensesThisMonth;
        private BigDecimal totalSavingsThisMonth;
        private BigDecimal remainingBalance;
        private List<CategoryExpense> expenseByCategory;
        private List<MonthlySummary> monthlySummary;
        private List<BillDTO> upcomingBills;
        private List<GoalDTO> activeGoals;

        public DashboardSummary() {}
        public BigDecimal getTotalIncomeThisMonth() { return totalIncomeThisMonth; }
        public void setTotalIncomeThisMonth(BigDecimal v) { this.totalIncomeThisMonth = v; }
        public BigDecimal getTotalExpensesThisMonth() { return totalExpensesThisMonth; }
        public void setTotalExpensesThisMonth(BigDecimal v) { this.totalExpensesThisMonth = v; }
        public BigDecimal getTotalSavingsThisMonth() { return totalSavingsThisMonth; }
        public void setTotalSavingsThisMonth(BigDecimal v) { this.totalSavingsThisMonth = v; }
        public BigDecimal getRemainingBalance() { return remainingBalance; }
        public void setRemainingBalance(BigDecimal v) { this.remainingBalance = v; }
        public List<CategoryExpense> getExpenseByCategory() { return expenseByCategory; }
        public void setExpenseByCategory(List<CategoryExpense> v) { this.expenseByCategory = v; }
        public List<MonthlySummary> getMonthlySummary() { return monthlySummary; }
        public void setMonthlySummary(List<MonthlySummary> v) { this.monthlySummary = v; }
        public List<BillDTO> getUpcomingBills() { return upcomingBills; }
        public void setUpcomingBills(List<BillDTO> v) { this.upcomingBills = v; }
        public List<GoalDTO> getActiveGoals() { return activeGoals; }
        public void setActiveGoals(List<GoalDTO> v) { this.activeGoals = v; }
    }

    public static class CategoryExpense {
        private String category;
        private BigDecimal amount;
        private Double percentage;

        public CategoryExpense() {}
        public CategoryExpense(String category, BigDecimal amount, Double percentage) {
            this.category = category;
            this.amount = amount;
            this.percentage = percentage;
        }
        public String getCategory() { return category; }
        public void setCategory(String category) { this.category = category; }
        public BigDecimal getAmount() { return amount; }
        public void setAmount(BigDecimal amount) { this.amount = amount; }
        public Double getPercentage() { return percentage; }
        public void setPercentage(Double percentage) { this.percentage = percentage; }
    }

    public static class MonthlySummary {
        private String month;
        private Integer year;
        private BigDecimal income;
        private BigDecimal expenses;
        private BigDecimal savings;

        public MonthlySummary() {}
        public MonthlySummary(String month, Integer year, BigDecimal income, BigDecimal expenses, BigDecimal savings) {
            this.month = month;
            this.year = year;
            this.income = income;
            this.expenses = expenses;
            this.savings = savings;
        }
        public String getMonth() { return month; }
        public void setMonth(String month) { this.month = month; }
        public Integer getYear() { return year; }
        public void setYear(Integer year) { this.year = year; }
        public BigDecimal getIncome() { return income; }
        public void setIncome(BigDecimal income) { this.income = income; }
        public BigDecimal getExpenses() { return expenses; }
        public void setExpenses(BigDecimal expenses) { this.expenses = expenses; }
        public BigDecimal getSavings() { return savings; }
        public void setSavings(BigDecimal savings) { this.savings = savings; }
    }

    // ============================================================
    // API RESPONSE WRAPPER
    // ============================================================
    public static class ApiResponse<T> {
        private boolean success;
        private String message;
        private T data;

        public ApiResponse() {}
        public ApiResponse(boolean success, String message, T data) {
            this.success = success;
            this.message = message;
            this.data = data;
        }

        public static <T> ApiResponse<T> success(T data, String message) {
            return new ApiResponse<>(true, message, data);
        }

        public static <T> ApiResponse<T> error(String message) {
            return new ApiResponse<>(false, message, null);
        }

        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        public T getData() { return data; }
        public void setData(T data) { this.data = data; }
    }
}
