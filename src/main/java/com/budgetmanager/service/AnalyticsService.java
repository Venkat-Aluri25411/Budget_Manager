package com.budgetmanager.service;

import com.budgetmanager.dto.DashboardMetricsDto;

public interface AnalyticsService {
    DashboardMetricsDto getAnalyticsData(int year);
}
