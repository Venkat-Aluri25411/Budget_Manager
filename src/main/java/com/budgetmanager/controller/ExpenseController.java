package com.budgetmanager.controller;

import com.budgetmanager.dto.ExpenseDto;
import com.budgetmanager.service.CategoryService;
import com.budgetmanager.service.ExpenseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/expenses")
@RequiredArgsConstructor
public class ExpenseController {

    private final ExpenseService expenseService;
    private final CategoryService categoryService;

    @GetMapping
    public String listExpenses(Model model) {
        model.addAttribute("expenses", expenseService.getAllExpenses());
        return "expense/list";
    }

    @GetMapping("/new")
    public String newExpenseForm(Model model) {
        model.addAttribute("expense", new ExpenseDto());
        model.addAttribute("categories", categoryService.getCategoriesByType("EXPENSE"));
        return "expense/form";
    }

    @PostMapping("/new")
    public String createExpense(@Valid @ModelAttribute("expense") ExpenseDto expenseDto,
                                BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("categories", categoryService.getCategoriesByType("EXPENSE"));
            return "expense/form";
        }
        expenseService.createExpense(expenseDto);
        return "redirect:/expenses?success";
    }
    
    @GetMapping("/delete/{id}")
    public String deleteExpense(@PathVariable Long id) {
        expenseService.deleteExpense(id);
        return "redirect:/expenses?deleted";
    }
}
