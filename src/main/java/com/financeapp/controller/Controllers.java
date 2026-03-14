package com.financeapp.controller;

import com.financeapp.config.SecurityUtils;
import com.financeapp.dto.DTOs.*;
import com.financeapp.entity.Expense;
import com.financeapp.service.*;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

// ============================================================
// AUTH CONTROLLER
// ============================================================
@RestController
@RequestMapping("/api/auth")
class AuthController {

    private final AuthService authService;
    private final SecurityUtils securityUtils;

    public AuthController(AuthService authService, SecurityUtils securityUtils) {
        this.authService = authService;
        this.securityUtils = securityUtils;
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(authService.register(request), "Registration successful"));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(ApiResponse.success(authService.login(request), "Login successful"));
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthResponse>> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return ResponseEntity.ok(ApiResponse.success(authService.refreshToken(request), "Token refreshed"));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout() {
        authService.logout(securityUtils.getCurrentUserId());
        return ResponseEntity.ok(ApiResponse.success(null, "Logged out successfully"));
    }
}

// ============================================================
// USER CONTROLLER
// ============================================================
@RestController
@RequestMapping("/api/users")
class UserController {

    private final UserService userService;
    private final SecurityUtils securityUtils;

    public UserController(UserService userService, SecurityUtils securityUtils) {
        this.userService = userService;
        this.securityUtils = securityUtils;
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserDTO>> getProfile() {
        return ResponseEntity.ok(ApiResponse.success(
                userService.getProfile(securityUtils.getCurrentUserId()), "Profile fetched"));
    }

    @PutMapping("/me")
    public ResponseEntity<ApiResponse<UserDTO>> updateProfile(@RequestBody UpdateProfileRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                userService.updateProfile(securityUtils.getCurrentUserId(), request), "Profile updated"));
    }

    @PutMapping("/me/password")
    public ResponseEntity<ApiResponse<Void>> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        userService.changePassword(securityUtils.getCurrentUserId(), request);
        return ResponseEntity.ok(ApiResponse.success(null, "Password changed successfully"));
    }
}

// ============================================================
// DASHBOARD CONTROLLER
// ============================================================
@RestController
@RequestMapping("/api/dashboard")
class DashboardController {

    private final DashboardService dashboardService;
    private final SecurityUtils securityUtils;

    public DashboardController(DashboardService dashboardService, SecurityUtils securityUtils) {
        this.dashboardService = dashboardService;
        this.securityUtils = securityUtils;
    }

    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<DashboardSummary>> getSummary() {
        return ResponseEntity.ok(ApiResponse.success(
                dashboardService.getDashboardSummary(securityUtils.getCurrentUserId()), "Dashboard data fetched"));
    }
}

// ============================================================
// INCOME CONTROLLER
// ============================================================
@RestController
@RequestMapping("/api/income")
class IncomeController {

    private final IncomeService incomeService;
    private final SecurityUtils securityUtils;

    public IncomeController(IncomeService incomeService, SecurityUtils securityUtils) {
        this.incomeService = incomeService;
        this.securityUtils = securityUtils;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<IncomeDTO>> add(@Valid @RequestBody IncomeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(incomeService.addIncome(securityUtils.getCurrentUserId(), request), "Income added"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<IncomeDTO>> update(@PathVariable Long id, @Valid @RequestBody IncomeRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                incomeService.updateIncome(securityUtils.getCurrentUserId(), id, request), "Income updated"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        incomeService.deleteIncome(securityUtils.getCurrentUserId(), id);
        return ResponseEntity.ok(ApiResponse.success(null, "Income deleted"));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<IncomeDTO>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success(
                incomeService.getAllIncome(securityUtils.getCurrentUserId()), "Income fetched"));
    }

    @GetMapping("/month")
    public ResponseEntity<ApiResponse<List<IncomeDTO>>> getByMonth(@RequestParam int month, @RequestParam int year) {
        return ResponseEntity.ok(ApiResponse.success(
                incomeService.getIncomeByMonth(securityUtils.getCurrentUserId(), month, year), "Income fetched"));
    }

    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<List<MonthlySummary>>> getMonthlySummary() {
        return ResponseEntity.ok(ApiResponse.success(
                incomeService.getMonthlySummary(securityUtils.getCurrentUserId()), "Summary fetched"));
    }
}

// ============================================================
// EXPENSE CONTROLLER
// ============================================================
@RestController
@RequestMapping("/api/expenses")
class ExpenseController {

    private final ExpenseService expenseService;
    private final SecurityUtils securityUtils;

    public ExpenseController(ExpenseService expenseService, SecurityUtils securityUtils) {
        this.expenseService = expenseService;
        this.securityUtils = securityUtils;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ExpenseDTO>> add(@Valid @RequestBody ExpenseRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(expenseService.addExpense(securityUtils.getCurrentUserId(), request), "Expense added"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ExpenseDTO>> update(@PathVariable Long id, @Valid @RequestBody ExpenseRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                expenseService.updateExpense(securityUtils.getCurrentUserId(), id, request), "Expense updated"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        expenseService.deleteExpense(securityUtils.getCurrentUserId(), id);
        return ResponseEntity.ok(ApiResponse.success(null, "Expense deleted"));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ExpenseDTO>>> getAll(
            @RequestParam(required = false) Expense.ExpenseCategory category) {
        Long userId = securityUtils.getCurrentUserId();
        List<ExpenseDTO> list = category != null
                ? expenseService.getExpensesByCategory(userId, category)
                : expenseService.getAllExpenses(userId);
        return ResponseEntity.ok(ApiResponse.success(list, "Expenses fetched"));
    }

    @GetMapping("/month")
    public ResponseEntity<ApiResponse<List<ExpenseDTO>>> getByMonth(@RequestParam int month, @RequestParam int year) {
        return ResponseEntity.ok(ApiResponse.success(
                expenseService.getExpensesByMonth(securityUtils.getCurrentUserId(), month, year), "Expenses fetched"));
    }

    @GetMapping("/range")
    public ResponseEntity<ApiResponse<List<ExpenseDTO>>> getByRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        return ResponseEntity.ok(ApiResponse.success(
                expenseService.getExpensesByDateRange(securityUtils.getCurrentUserId(), start, end), "Expenses fetched"));
    }

    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<List<MonthlySummary>>> getMonthlySummary() {
        return ResponseEntity.ok(ApiResponse.success(
                expenseService.getMonthlySummary(securityUtils.getCurrentUserId()), "Summary fetched"));
    }
}

// ============================================================
// BUDGET CONTROLLER
// ============================================================
@RestController
@RequestMapping("/api/budgets")
class BudgetController {

    private final BudgetService budgetService;
    private final SecurityUtils securityUtils;

    public BudgetController(BudgetService budgetService, SecurityUtils securityUtils) {
        this.budgetService = budgetService;
        this.securityUtils = securityUtils;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<BudgetDTO>> createOrUpdate(@Valid @RequestBody BudgetRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                budgetService.createOrUpdateBudget(securityUtils.getCurrentUserId(), request), "Budget saved"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        budgetService.deleteBudget(securityUtils.getCurrentUserId(), id);
        return ResponseEntity.ok(ApiResponse.success(null, "Budget deleted"));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<BudgetDTO>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success(
                budgetService.getAllBudgets(securityUtils.getCurrentUserId()), "Budgets fetched"));
    }

    @GetMapping("/month")
    public ResponseEntity<ApiResponse<List<BudgetDTO>>> getByMonth(@RequestParam int month, @RequestParam int year) {
        return ResponseEntity.ok(ApiResponse.success(
                budgetService.getBudgetsByMonth(securityUtils.getCurrentUserId(), month, year), "Budgets fetched"));
    }
}

// ============================================================
// GOAL CONTROLLER
// ============================================================
@RestController
@RequestMapping("/api/goals")
class GoalController {

    private final GoalService goalService;
    private final SecurityUtils securityUtils;

    public GoalController(GoalService goalService, SecurityUtils securityUtils) {
        this.goalService = goalService;
        this.securityUtils = securityUtils;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<GoalDTO>> create(@Valid @RequestBody GoalRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(goalService.createGoal(securityUtils.getCurrentUserId(), request), "Goal created"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<GoalDTO>> update(@PathVariable Long id, @Valid @RequestBody GoalRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                goalService.updateGoal(securityUtils.getCurrentUserId(), id, request), "Goal updated"));
    }

    @PostMapping("/{id}/contribute")
    public ResponseEntity<ApiResponse<GoalDTO>> contribute(@PathVariable Long id, @RequestParam BigDecimal amount) {
        return ResponseEntity.ok(ApiResponse.success(
                goalService.addContribution(securityUtils.getCurrentUserId(), id, amount), "Contribution added"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        goalService.deleteGoal(securityUtils.getCurrentUserId(), id);
        return ResponseEntity.ok(ApiResponse.success(null, "Goal deleted"));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<GoalDTO>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success(
                goalService.getAllGoals(securityUtils.getCurrentUserId()), "Goals fetched"));
    }
}

// ============================================================
// BILL CONTROLLER
// ============================================================
@RestController
@RequestMapping("/api/bills")
class BillController {

    private final BillService billService;
    private final SecurityUtils securityUtils;

    public BillController(BillService billService, SecurityUtils securityUtils) {
        this.billService = billService;
        this.securityUtils = securityUtils;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<BillDTO>> create(@Valid @RequestBody BillRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(billService.createBill(securityUtils.getCurrentUserId(), request), "Bill created"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<BillDTO>> update(@PathVariable Long id, @Valid @RequestBody BillRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                billService.updateBill(securityUtils.getCurrentUserId(), id, request), "Bill updated"));
    }

    @PutMapping("/{id}/pay")
    public ResponseEntity<ApiResponse<BillDTO>> markPaid(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(
                billService.markAsPaid(securityUtils.getCurrentUserId(), id), "Bill marked as paid"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        billService.deleteBill(securityUtils.getCurrentUserId(), id);
        return ResponseEntity.ok(ApiResponse.success(null, "Bill deleted"));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<BillDTO>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success(
                billService.getAllBills(securityUtils.getCurrentUserId()), "Bills fetched"));
    }

    @GetMapping("/upcoming")
    public ResponseEntity<ApiResponse<List<BillDTO>>> getUpcoming(@RequestParam(defaultValue = "30") int days) {
        return ResponseEntity.ok(ApiResponse.success(
                billService.getUpcomingBills(securityUtils.getCurrentUserId(), days), "Upcoming bills fetched"));
    }

    @GetMapping("/overdue")
    public ResponseEntity<ApiResponse<List<BillDTO>>> getOverdue() {
        return ResponseEntity.ok(ApiResponse.success(
                billService.getOverdueBills(securityUtils.getCurrentUserId()), "Overdue bills fetched"));
    }
}
