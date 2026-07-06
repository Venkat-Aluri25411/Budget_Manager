package com.budgetmanager.service;

import com.budgetmanager.dto.ExpenseDto;
import java.util.List;

public interface ExpenseService {
    ExpenseDto createExpense(ExpenseDto expenseDto);
    ExpenseDto updateExpense(Long id, ExpenseDto expenseDto);
    void deleteExpense(Long id);
    ExpenseDto getExpenseById(Long id);
    List<ExpenseDto> getAllExpenses();
    List<ExpenseDto> getRecentExpenses(int limit);
}
