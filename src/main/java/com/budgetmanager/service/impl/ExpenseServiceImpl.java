package com.budgetmanager.service.impl;

import com.budgetmanager.dto.ExpenseDto;
import com.budgetmanager.entity.Category;
import com.budgetmanager.entity.Expense;
import com.budgetmanager.entity.User;
import com.budgetmanager.exception.ResourceNotFoundException;
import com.budgetmanager.repository.CategoryRepository;
import com.budgetmanager.repository.ExpenseRepository;
import com.budgetmanager.service.ExpenseService;
import com.budgetmanager.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ExpenseServiceImpl implements ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final CategoryRepository categoryRepository;
    private final UserService userService;

    @Override
    public ExpenseDto createExpense(ExpenseDto expenseDto) {
        User user = userService.getCurrentUser();
        log.info("Creating new expense for user: {}, amount: {}", user.getUsername(), expenseDto.getAmount());

        Category category = categoryRepository.findById(expenseDto.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + expenseDto.getCategoryId()));

        Expense expense = new Expense();
        expense.setAmount(expenseDto.getAmount());
        expense.setDate(expenseDto.getDate());
        expense.setDescription(expenseDto.getDescription());
        expense.setCategory(category);
        expense.setUser(user);

        Expense saved = expenseRepository.save(expense);
        return mapToDto(saved);
    }

    @Override
    public ExpenseDto updateExpense(Long id, ExpenseDto expenseDto) {
        User user = userService.getCurrentUser();
        log.info("Updating expense id: {} for user: {}", id, user.getUsername());

        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Expense not found"));

        if (!expense.getUser().getId().equals(user.getId())) {
            throw new IllegalArgumentException("Cannot update other user's expense");
        }

        Category category = categoryRepository.findById(expenseDto.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        expense.setAmount(expenseDto.getAmount());
        expense.setDate(expenseDto.getDate());
        expense.setDescription(expenseDto.getDescription());
        expense.setCategory(category);

        Expense updated = expenseRepository.save(expense);
        return mapToDto(updated);
    }

    @Override
    public void deleteExpense(Long id) {
        User user = userService.getCurrentUser();
        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Expense not found"));

        if (!expense.getUser().getId().equals(user.getId())) {
            throw new IllegalArgumentException("Cannot delete other user's expense");
        }
        
        log.info("Deleting expense id: {}", id);
        expenseRepository.delete(expense);
    }

    @Override
    public ExpenseDto getExpenseById(Long id) {
        User user = userService.getCurrentUser();
        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Expense not found"));

        if (!expense.getUser().getId().equals(user.getId())) {
            throw new IllegalArgumentException("Access denied");
        }
        return mapToDto(expense);
    }

    @Override
    public List<ExpenseDto> getAllExpenses() {
        User user = userService.getCurrentUser();
        return expenseRepository.findByUser(user).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<ExpenseDto> getRecentExpenses(int limit) {
        User user = userService.getCurrentUser();
        return expenseRepository.findTop10ByUserOrderByDateDesc(user).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    private ExpenseDto mapToDto(Expense expense) {
        ExpenseDto dto = new ExpenseDto();
        dto.setId(expense.getId());
        dto.setAmount(expense.getAmount());
        dto.setDate(expense.getDate());
        dto.setDescription(expense.getDescription());
        dto.setCategoryId(expense.getCategory().getId());
        dto.setCategoryName(expense.getCategory().getName());
        return dto;
    }
}
