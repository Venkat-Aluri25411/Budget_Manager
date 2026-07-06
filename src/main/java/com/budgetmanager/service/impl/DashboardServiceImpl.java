package com.budgetmanager.service.impl;

import com.budgetmanager.dto.DashboardMetricsDto;
import com.budgetmanager.dto.ExpenseDto;
import com.budgetmanager.entity.User;
import com.budgetmanager.repository.BudgetRepository;
import com.budgetmanager.repository.ExpenseRepository;
import com.budgetmanager.repository.IncomeRepository;
import com.budgetmanager.repository.SavingsGoalRepository;
import com.budgetmanager.service.DashboardService;
import com.budgetmanager.service.ExpenseService;
import com.budgetmanager.service.UserService;
import com.budgetmanager.util.CalculationUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final IncomeRepository incomeRepository;
    private final ExpenseRepository expenseRepository;
    private final BudgetRepository budgetRepository;
    private final SavingsGoalRepository savingsGoalRepository;
    private final ExpenseService expenseService;
    private final UserService userService;

    @Override
    public DashboardMetricsDto getDashboardMetrics(int month, int year) {
        User user = userService.getCurrentUser();
        
        BigDecimal totalIncome = CalculationUtil.getSafeBigDecimal(
                incomeRepository.calculateMonthlyIncome(user, month, year));
                
        BigDecimal totalExpense = CalculationUtil.getSafeBigDecimal(
                expenseRepository.calculateMonthlyExpense(user, month, year));
                
        BigDecimal remainingBalance = totalIncome.subtract(totalExpense);
        
        BigDecimal currentMonthBudget = CalculationUtil.getSafeBigDecimal(
                budgetRepository.findByUserAndMonthAndYear(user, month, year).stream()
                        .map(b -> b.getAmount())
                        .reduce(BigDecimal.ZERO, BigDecimal::add)
        );
        
        BigDecimal budgetUsagePercentage = CalculationUtil.calculatePercentage(totalExpense, currentMonthBudget);
        
        String overallBudgetStatus = "WITHIN_BUDGET";
        if (budgetUsagePercentage.compareTo(new BigDecimal("100")) > 0) {
            overallBudgetStatus = "EXCEEDED";
        } else if (budgetUsagePercentage.compareTo(new BigDecimal("80")) >= 0) {
            overallBudgetStatus = "WARNING";
        }

        List<ExpenseDto> recentExpenses = expenseService.getRecentExpenses(5);
        
        return DashboardMetricsDto.builder()
                .totalIncome(totalIncome)
                .totalExpenses(totalExpense)
                .remainingBalance(remainingBalance)
                .currentMonthBudget(currentMonthBudget)
                .currentMonthBudgetUsed(totalExpense)
                .budgetUsagePercentage(budgetUsagePercentage)
                .overallBudgetStatus(overallBudgetStatus)
                .recentTransactions(recentExpenses)
                .totalSavingsProgress(BigDecimal.ZERO) // Simplified for dashboard
                .build();
    }
}
