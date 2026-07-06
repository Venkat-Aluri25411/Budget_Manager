package com.budgetmanager.controller;

import com.budgetmanager.dto.BudgetDto;
import com.budgetmanager.service.BudgetService;
import com.budgetmanager.service.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@Controller
@RequestMapping("/budgets")
@RequiredArgsConstructor
public class BudgetController {

    private final BudgetService budgetService;
    private final CategoryService categoryService;

    @GetMapping
    public String listBudgets(@RequestParam(required = false) Integer month,
                              @RequestParam(required = false) Integer year,
                              Model model) {
        if (month == null) month = LocalDate.now().getMonthValue();
        if (year == null) year = LocalDate.now().getYear();

        model.addAttribute("budgets", budgetService.getBudgetsForMonth(month, year));
        model.addAttribute("currentMonth", month);
        model.addAttribute("currentYear", year);
        return "budget/list";
    }

    @GetMapping("/new")
    public String newBudgetForm(Model model) {
        model.addAttribute("budget", new BudgetDto());
        model.addAttribute("categories", categoryService.getCategoriesByType("EXPENSE"));
        return "budget/form";
    }

    @PostMapping("/new")
    public String createBudget(@Valid @ModelAttribute("budget") BudgetDto budgetDto,
                               BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("categories", categoryService.getCategoriesByType("EXPENSE"));
            return "budget/form";
        }
        try {
            budgetService.createBudget(budgetDto);
            return "redirect:/budgets?success";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("categories", categoryService.getCategoriesByType("EXPENSE"));
            return "budget/form";
        }
    }
    
    @GetMapping("/delete/{id}")
    public String deleteBudget(@PathVariable Long id) {
        budgetService.deleteBudget(id);
        return "redirect:/budgets?deleted";
    }
}
