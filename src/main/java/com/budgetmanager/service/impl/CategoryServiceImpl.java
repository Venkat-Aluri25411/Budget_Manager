package com.budgetmanager.service.impl;

import com.budgetmanager.dto.CategoryDto;
import com.budgetmanager.entity.Category;
import com.budgetmanager.entity.User;
import com.budgetmanager.enums.ExpenseCategory;
import com.budgetmanager.enums.IncomeCategory;
import com.budgetmanager.exception.ResourceNotFoundException;
import com.budgetmanager.repository.CategoryRepository;
import com.budgetmanager.service.CategoryService;
import com.budgetmanager.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final UserService userService;

    @Override
    public CategoryDto createCategory(CategoryDto categoryDto) {
        User user = userService.getCurrentUser();
        log.info("Creating new category: {} for user: {}", categoryDto.getName(), user.getUsername());
        
        Category category = new Category();
        category.setName(categoryDto.getName());
        category.setType(categoryDto.getType());
        category.setUser(user);
        
        Category saved = categoryRepository.save(category);
        return mapToDto(saved);
    }

    @Override
    public List<CategoryDto> getAllCategories() {
        User user = userService.getCurrentUser();
        return categoryRepository.findByUserOrUserIsNull(user).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<CategoryDto> getCategoriesByType(String type) {
        User user = userService.getCurrentUser();
        return categoryRepository.findByTypeAndUserOrUserIsNull(type, user).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public Category getCategoryById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));
    }

    @Override
    public void deleteCategory(Long id) {
        User user = userService.getCurrentUser();
        log.info("Deleting category id: {} by user: {}", id, user.getUsername());
        Category category = getCategoryById(id);
        
        if (category.getUser() == null || !category.getUser().getId().equals(user.getId())) {
            throw new IllegalArgumentException("Cannot delete default or other user's category");
        }
        categoryRepository.delete(category);
    }

    @Override
    public void createDefaultCategoriesForUser() {
        // Implementation handled globally for now via userIsNull in repository queries
    }

    private CategoryDto mapToDto(Category category) {
        CategoryDto dto = new CategoryDto();
        dto.setId(category.getId());
        dto.setName(category.getName());
        dto.setType(category.getType());
        return dto;
    }
}
