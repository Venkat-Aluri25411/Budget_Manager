package com.budgetmanager.service;

import com.budgetmanager.dto.BudgetDto;
import java.util.List;

public interface BudgetService {
    BudgetDto createBudget(BudgetDto budgetDto);
    BudgetDto updateBudget(Long id, BudgetDto budgetDto);
    void deleteBudget(Long id);
    List<BudgetDto> getBudgetsForMonth(int month, int year);
    List<BudgetDto> getAllBudgets();
    BudgetDto getBudgetById(Long id);
}
