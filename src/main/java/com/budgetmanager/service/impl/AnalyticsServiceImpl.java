package com.budgetmanager.service.impl;

import com.budgetmanager.dto.DashboardMetricsDto;
import com.budgetmanager.entity.User;
import com.budgetmanager.repository.ExpenseRepository;
import com.budgetmanager.repository.IncomeRepository;
import com.budgetmanager.service.AnalyticsService;
import com.budgetmanager.service.UserService;
import com.budgetmanager.util.CalculationUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AnalyticsServiceImpl implements AnalyticsService {

    private final ExpenseRepository expenseRepository;
    private final IncomeRepository incomeRepository;
    private final UserService userService;

    @Override
    public DashboardMetricsDto getAnalyticsData(int year) {
        User user = userService.getCurrentUser();
        
        List<String> trendLabels = new ArrayList<>();
        List<BigDecimal> expenseTrendData = new ArrayList<>();
        List<BigDecimal> incomeTrendData = new ArrayList<>();

        String[] months = {"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};

        for (int i = 1; i <= 12; i++) {
            trendLabels.add(months[i - 1]);
            
            BigDecimal monthlyExp = CalculationUtil.getSafeBigDecimal(
                    expenseRepository.calculateMonthlyExpense(user, i, year));
            expenseTrendData.add(monthlyExp);
            
            BigDecimal monthlyInc = CalculationUtil.getSafeBigDecimal(
                    incomeRepository.calculateMonthlyIncome(user, i, year));
            incomeTrendData.add(monthlyInc);
        }
        
        // For pie chart
        List<String> chartLabels = new ArrayList<>();
        List<BigDecimal> chartData = new ArrayList<>();
        List<Object[]> categoryWise = expenseRepository.getCategoryWiseExpenseReport(user, java.time.LocalDate.now().getMonthValue(), year);
        
        for (Object[] row : categoryWise) {
            chartLabels.add((String) row[0]);
            chartData.add((BigDecimal) row[1]);
        }

        return DashboardMetricsDto.builder()
                .trendLabels(trendLabels)
                .expenseTrendData(expenseTrendData)
                .incomeTrendData(incomeTrendData)
                .chartLabels(chartLabels)
                .chartData(chartData)
                .build();
    }
}
