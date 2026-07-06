package com.budgetmanager.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@Builder
public class ReportDto {
    private int month;
    private int year;
    private BigDecimal totalIncome;
    private BigDecimal totalExpense;
    private BigDecimal savings;
    private String highestSpendingCategory;
    private BigDecimal highestSpendingAmount;
    
    private List<ExpenseDto> expenses;
    private List<IncomeDto> incomes;
    
    private Map<String, BigDecimal> categoryWiseExpenses;
}
