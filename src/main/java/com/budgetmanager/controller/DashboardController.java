package com.budgetmanager.controller;

import com.budgetmanager.dto.DashboardMetricsDto;
import com.budgetmanager.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;

@Controller
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping(value = {"/", "/dashboard"})
    public String dashboard(@RequestParam(required = false) Integer month,
                            @RequestParam(required = false) Integer year,
                            Model model) {
        if (month == null) {
            month = LocalDate.now().getMonthValue();
        }
        if (year == null) {
            year = LocalDate.now().getYear();
        }

        DashboardMetricsDto metrics = dashboardService.getDashboardMetrics(month, year);
        model.addAttribute("metrics", metrics);
        model.addAttribute("currentMonth", month);
        model.addAttribute("currentYear", year);

        return "dashboard";
    }
}
