package com.budgetmanager.service.impl;

import com.budgetmanager.dto.ExpenseDto;
import com.budgetmanager.dto.IncomeDto;
import com.budgetmanager.dto.ReportDto;
import com.budgetmanager.entity.User;
import com.budgetmanager.repository.ExpenseRepository;
import com.budgetmanager.repository.IncomeRepository;
import com.budgetmanager.service.ReportService;
import com.budgetmanager.service.UserService;
import com.budgetmanager.util.CalculationUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private final ExpenseRepository expenseRepository;
    private final IncomeRepository incomeRepository;
    private final UserService userService;

    @Override
    public ReportDto generateMonthlyReport(int month, int year) {
        User user = userService.getCurrentUser();

        BigDecimal totalIncome = CalculationUtil.getSafeBigDecimal(
                incomeRepository.calculateMonthlyIncome(user, month, year));
        BigDecimal totalExpense = CalculationUtil.getSafeBigDecimal(
                expenseRepository.calculateMonthlyExpense(user, month, year));
        BigDecimal savings = totalIncome.subtract(totalExpense);

        List<Object[]> categoryWise = expenseRepository.getCategoryWiseExpenseReport(user, month, year);
        Map<String, BigDecimal> categoryWiseExpenses = new HashMap<>();
        String highestCategory = "N/A";
        BigDecimal highestAmount = BigDecimal.ZERO;

        for (Object[] row : categoryWise) {
            String cat = (String) row[0];
            BigDecimal amt = (BigDecimal) row[1];
            categoryWiseExpenses.put(cat, amt);

            if (amt.compareTo(highestAmount) > 0) {
                highestAmount = amt;
                highestCategory = cat;
            }
        }

        List<ExpenseDto> expenses = expenseRepository.findByMonth(user, month, year).stream()
                .map(e -> {
                    ExpenseDto dto = new ExpenseDto();
                    dto.setId(e.getId());
                    dto.setAmount(e.getAmount());
                    dto.setDate(e.getDate());
                    dto.setDescription(e.getDescription());
                    dto.setCategoryName(e.getCategory().getName());
                    return dto;
                }).collect(Collectors.toList());

        List<IncomeDto> incomes = incomeRepository.findByMonth(user, month, year).stream()
                .map(i -> {
                    IncomeDto dto = new IncomeDto();
                    dto.setId(i.getId());
                    dto.setAmount(i.getAmount());
                    dto.setDate(i.getDate());
                    dto.setDescription(i.getDescription());
                    dto.setCategoryName(i.getCategory().getName());
                    return dto;
                }).collect(Collectors.toList());

        return ReportDto.builder()
                .month(month)
                .year(year)
                .totalIncome(totalIncome)
                .totalExpense(totalExpense)
                .savings(savings)
                .highestSpendingCategory(highestCategory)
                .highestSpendingAmount(highestAmount)
                .categoryWiseExpenses(categoryWiseExpenses)
                .expenses(expenses)
                .incomes(incomes)
                .build();
    }
}
