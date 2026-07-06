package com.budgetmanager.controller;

import com.budgetmanager.dto.DashboardMetricsDto;
import com.budgetmanager.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;

@Controller
@RequestMapping("/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping
    public String getAnalytics(@RequestParam(required = false) Integer year, Model model) {
        if (year == null) year = LocalDate.now().getYear();

        DashboardMetricsDto metrics = analyticsService.getAnalyticsData(year);
        model.addAttribute("metrics", metrics);
        model.addAttribute("currentYear", year);
        
        return "analytics/view";
    }
}
