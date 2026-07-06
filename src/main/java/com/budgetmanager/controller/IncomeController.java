package com.budgetmanager.controller;

import com.budgetmanager.dto.IncomeDto;
import com.budgetmanager.service.CategoryService;
import com.budgetmanager.service.IncomeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/incomes")
@RequiredArgsConstructor
public class IncomeController {

    private final IncomeService incomeService;
    private final CategoryService categoryService;

    @GetMapping
    public String listIncomes(Model model) {
        model.addAttribute("incomes", incomeService.getAllIncomes());
        return "income/list";
    }

    @GetMapping("/new")
    public String newIncomeForm(Model model) {
        model.addAttribute("income", new IncomeDto());
        model.addAttribute("categories", categoryService.getCategoriesByType("INCOME"));
        return "income/form";
    }

    @PostMapping("/new")
    public String createIncome(@Valid @ModelAttribute("income") IncomeDto incomeDto,
                                BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("categories", categoryService.getCategoriesByType("INCOME"));
            return "income/form";
        }
        incomeService.createIncome(incomeDto);
        return "redirect:/incomes?success";
    }
    
    @GetMapping("/delete/{id}")
    public String deleteIncome(@PathVariable Long id) {
        incomeService.deleteIncome(id);
        return "redirect:/incomes?deleted";
    }
}
