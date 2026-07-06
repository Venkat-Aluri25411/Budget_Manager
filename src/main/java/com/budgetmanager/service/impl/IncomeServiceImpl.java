package com.budgetmanager.service.impl;

import com.budgetmanager.dto.IncomeDto;
import com.budgetmanager.entity.Category;
import com.budgetmanager.entity.Income;
import com.budgetmanager.entity.User;
import com.budgetmanager.exception.ResourceNotFoundException;
import com.budgetmanager.repository.CategoryRepository;
import com.budgetmanager.repository.IncomeRepository;
import com.budgetmanager.service.IncomeService;
import com.budgetmanager.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class IncomeServiceImpl implements IncomeService {

    private final IncomeRepository incomeRepository;
    private final CategoryRepository categoryRepository;
    private final UserService userService;

    @Override
    public IncomeDto createIncome(IncomeDto incomeDto) {
        User user = userService.getCurrentUser();
        log.info("Creating new income for user: {}, amount: {}", user.getUsername(), incomeDto.getAmount());

        Category category = categoryRepository.findById(incomeDto.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + incomeDto.getCategoryId()));

        Income income = new Income();
        income.setAmount(incomeDto.getAmount());
        income.setDate(incomeDto.getDate());
        income.setDescription(incomeDto.getDescription());
        income.setCategory(category);
        income.setUser(user);

        Income saved = incomeRepository.save(income);
        return mapToDto(saved);
    }

    @Override
    public IncomeDto updateIncome(Long id, IncomeDto incomeDto) {
        User user = userService.getCurrentUser();
        Income income = incomeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Income not found"));

        if (!income.getUser().getId().equals(user.getId())) {
            throw new IllegalArgumentException("Cannot update other user's income");
        }

        Category category = categoryRepository.findById(incomeDto.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        income.setAmount(incomeDto.getAmount());
        income.setDate(incomeDto.getDate());
        income.setDescription(incomeDto.getDescription());
        income.setCategory(category);

        Income updated = incomeRepository.save(income);
        return mapToDto(updated);
    }

    @Override
    public void deleteIncome(Long id) {
        User user = userService.getCurrentUser();
        Income income = incomeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Income not found"));

        if (!income.getUser().getId().equals(user.getId())) {
            throw new IllegalArgumentException("Cannot delete other user's income");
        }
        
        incomeRepository.delete(income);
    }

    @Override
    public IncomeDto getIncomeById(Long id) {
        User user = userService.getCurrentUser();
        Income income = incomeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Income not found"));

        if (!income.getUser().getId().equals(user.getId())) {
            throw new IllegalArgumentException("Access denied");
        }
        return mapToDto(income);
    }

    @Override
    public List<IncomeDto> getAllIncomes() {
        User user = userService.getCurrentUser();
        return incomeRepository.findByUser(user).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    private IncomeDto mapToDto(Income income) {
        IncomeDto dto = new IncomeDto();
        dto.setId(income.getId());
        dto.setAmount(income.getAmount());
        dto.setDate(income.getDate());
        dto.setDescription(income.getDescription());
        dto.setCategoryId(income.getCategory().getId());
        dto.setCategoryName(income.getCategory().getName());
        return dto;
    }
}
