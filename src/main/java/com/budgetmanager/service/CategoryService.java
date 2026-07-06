package com.budgetmanager.service;

import com.budgetmanager.dto.CategoryDto;
import com.budgetmanager.entity.Category;

import java.util.List;

public interface CategoryService {
    CategoryDto createCategory(CategoryDto categoryDto);
    List<CategoryDto> getAllCategories();
    List<CategoryDto> getCategoriesByType(String type);
    Category getCategoryById(Long id);
    void deleteCategory(Long id);
    void createDefaultCategoriesForUser();
}
