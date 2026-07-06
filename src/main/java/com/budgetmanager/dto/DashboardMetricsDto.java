package com.budgetmanager.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
public class DashboardMetricsDto {
    private BigDecimal totalIncome;
    private BigDecimal totalExpenses;
    private BigDecimal remainingBalance;
    private BigDecimal currentMonthBudget;
    private BigDecimal currentMonthBudgetUsed;
    private BigDecimal budgetUsagePercentage;
    private String overallBudgetStatus;
    private BigDecimal totalSavingsProgress; // Overall savings percentage
    
    private List<ExpenseDto> recentTransactions;
    
    // For Charts
    private List<String> chartLabels; // e.g. ["Housing", "Food", "Transport"]
    private List<BigDecimal> chartData; // e.g. [1500, 500, 200]
    
    private List<String> trendLabels; // e.g. ["Jan", "Feb", "Mar"]
    private List<BigDecimal> expenseTrendData;
    private List<BigDecimal> incomeTrendData;
}
