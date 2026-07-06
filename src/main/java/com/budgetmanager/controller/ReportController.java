package com.budgetmanager.controller;

import com.budgetmanager.dto.ReportDto;
import com.budgetmanager.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;

@Controller
@RequestMapping("/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @GetMapping
    public String monthlyReport(@RequestParam(required = false) Integer month,
                                @RequestParam(required = false) Integer year,
                                Model model) {
        if (month == null) month = LocalDate.now().getMonthValue();
        if (year == null) year = LocalDate.now().getYear();

        ReportDto report = reportService.generateMonthlyReport(month, year);
        model.addAttribute("report", report);
        
        return "report/monthly";
    }
}
