package com.budgetmanager.util;

import java.math.BigDecimal;

public class ValidationUtil {
    
    public static boolean isPositive(BigDecimal value) {
        return value != null && value.compareTo(BigDecimal.ZERO) > 0;
    }
    
    public static boolean isValidMonth(int month) {
        return month >= 1 && month <= 12;
    }
    
    public static boolean isValidYear(int year) {
        return year >= 2000 && year <= 2100; // arbitrary reasonable range
    }
}
