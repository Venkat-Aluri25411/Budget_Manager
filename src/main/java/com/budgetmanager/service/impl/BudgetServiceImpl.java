package com.budgetmanager.service.impl;

import com.budgetmanager.dto.BudgetDto;
import com.budgetmanager.entity.Budget;
import com.budgetmanager.entity.Category;
import com.budgetmanager.entity.User;
import com.budgetmanager.enums.BudgetStatus;
import com.budgetmanager.exception.ResourceNotFoundException;
import com.budgetmanager.repository.BudgetRepository;
import com.budgetmanager.repository.CategoryRepository;
import com.budgetmanager.repository.ExpenseRepository;
import com.budgetmanager.service.BudgetService;
import com.budgetmanager.service.UserService;
import com.budgetmanager.util.CalculationUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class BudgetServiceImpl implements BudgetService {

    private final BudgetRepository budgetRepository;
    private final ExpenseRepository expenseRepository;
    private final CategoryRepository categoryRepository;
    private final UserService userService;

    @Override
    public BudgetDto createBudget(BudgetDto budgetDto) {
        User user = userService.getCurrentUser();
        log.info("Creating budget for user: {} month: {} year: {}", user.getUsername(), budgetDto.getMonth(), budgetDto.getYear());

        Category category = categoryRepository.findById(budgetDto.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        if (budgetRepository.findByUserAndCategoryAndMonthAndYear(user, category, budgetDto.getMonth(), budgetDto.getYear()).isPresent()) {
            throw new IllegalArgumentException("Budget already exists for this category in the specified month and year");
        }

        Budget budget = new Budget();
        budget.setAmount(budgetDto.getAmount());
        budget.setMonth(budgetDto.getMonth());
        budget.setYear(budgetDto.getYear());
        budget.setCategory(category);
        budget.setUser(user);
        budget.setStatus(BudgetStatus.WITHIN_BUDGET);

        Budget saved = budgetRepository.save(budget);
        return enrichBudgetDto(saved);
    }

    @Override
    public BudgetDto updateBudget(Long id, BudgetDto budgetDto) {
        User user = userService.getCurrentUser();
        Budget budget = budgetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Budget not found"));

        if (!budget.getUser().getId().equals(user.getId())) {
            throw new IllegalArgumentException("Cannot update other user's budget");
        }

        budget.setAmount(budgetDto.getAmount());
        Budget updated = budgetRepository.save(budget);
        
        log.info("Updated budget id: {}", id);
        return enrichBudgetDto(updated);
    }

    @Override
    public void deleteBudget(Long id) {
        User user = userService.getCurrentUser();
        Budget budget = budgetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Budget not found"));

        if (!budget.getUser().getId().equals(user.getId())) {
            throw new IllegalArgumentException("Cannot delete other user's budget");
        }
        
        budgetRepository.delete(budget);
    }

    @Override
    public List<BudgetDto> getBudgetsForMonth(int month, int year) {
        User user = userService.getCurrentUser();
        return budgetRepository.findByUserAndMonthAndYear(user, month, year).stream()
                .map(this::enrichBudgetDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<BudgetDto> getAllBudgets() {
        User user = userService.getCurrentUser();
        return budgetRepository.findByUser(user).stream()
                .map(this::enrichBudgetDto)
                .collect(Collectors.toList());
    }

    @Override
    public BudgetDto getBudgetById(Long id) {
        User user = userService.getCurrentUser();
        Budget budget = budgetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Budget not found"));

        if (!budget.getUser().getId().equals(user.getId())) {
            throw new IllegalArgumentException("Access denied");
        }
        return enrichBudgetDto(budget);
    }

    private BudgetDto enrichBudgetDto(Budget budget) {
        BudgetDto dto = new BudgetDto();
        dto.setId(budget.getId());
        dto.setAmount(budget.getAmount());
        dto.setMonth(budget.getMonth());
        dto.setYear(budget.getYear());
        dto.setCategoryId(budget.getCategory().getId());
        dto.setCategoryName(budget.getCategory().getName());

        BigDecimal usedAmount = expenseRepository.calculateCategoryExpense(
                budget.getCategory(), budget.getUser(), budget.getMonth(), budget.getYear());
        usedAmount = CalculationUtil.getSafeBigDecimal(usedAmount);
        
        dto.setUsedAmount(usedAmount);
        
        BigDecimal remainingAmount = budget.getAmount().subtract(usedAmount);
        dto.setRemainingAmount(remainingAmount);
        
        BigDecimal usagePercentage = CalculationUtil.calculatePercentage(usedAmount, budget.getAmount());
        dto.setUsagePercentage(usagePercentage);

        if (usagePercentage.compareTo(new BigDecimal("100")) > 0) {
            dto.setStatus(BudgetStatus.EXCEEDED);
        } else if (usagePercentage.compareTo(new BigDecimal("80")) >= 0) {
            dto.setStatus(BudgetStatus.WARNING);
        } else {
            dto.setStatus(BudgetStatus.WITHIN_BUDGET);
        }

        budget.setStatus(dto.getStatus());
        budgetRepository.save(budget); // Update status in DB

        return dto;
    }
}
