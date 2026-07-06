package com.budgetmanager.config;

import com.budgetmanager.entity.Category;
import com.budgetmanager.enums.ExpenseCategory;
import com.budgetmanager.enums.IncomeCategory;
import com.budgetmanager.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final CategoryRepository categoryRepository;

    @Override
    public void run(String... args) throws Exception {
        if (categoryRepository.count() == 0) {
            log.info("No categories found. Initializing default categories...");

            // Initialize Expense Categories
            for (ExpenseCategory expenseCategory : ExpenseCategory.values()) {
                Category category = new Category();
                category.setName(expenseCategory.name());
                category.setType("EXPENSE");
                categoryRepository.save(category);
            }

            // Initialize Income Categories
            for (IncomeCategory incomeCategory : IncomeCategory.values()) {
                Category category = new Category();
                category.setName(incomeCategory.name());
                category.setType("INCOME");
                categoryRepository.save(category);
            }

            log.info("Default categories initialized successfully.");
        }
    }
}
