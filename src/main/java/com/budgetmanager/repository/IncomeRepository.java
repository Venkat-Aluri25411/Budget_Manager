package com.budgetmanager.repository;

import com.budgetmanager.entity.Category;
import com.budgetmanager.entity.Income;
import com.budgetmanager.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface IncomeRepository extends JpaRepository<Income, Long> {

    List<Income> findByUser(User user);
    
    List<Income> findByCategory(Category category);
    
    List<Income> findByUserAndDateBetween(User user, LocalDate startDate, LocalDate endDate);
    
    @Query("SELECT i FROM Income i WHERE i.user = :user AND MONTH(i.date) = :month AND YEAR(i.date) = :year")
    List<Income> findByMonth(@Param("user") User user, @Param("month") int month, @Param("year") int year);
    
    List<Income> findTop10ByUserOrderByDateDesc(User user);
    
    @Query("SELECT SUM(i.amount) FROM Income i WHERE i.user = :user AND MONTH(i.date) = :month AND YEAR(i.date) = :year")
    BigDecimal calculateMonthlyIncome(@Param("user") User user, @Param("month") int month, @Param("year") int year);
    
    @Query("SELECT SUM(i.amount) FROM Income i WHERE i.category = :category AND i.user = :user AND MONTH(i.date) = :month AND YEAR(i.date) = :year")
    BigDecimal calculateCategoryIncome(@Param("category") Category category, @Param("user") User user, @Param("month") int month, @Param("year") int year);
    
    @Query("SELECT SUM(i.amount) FROM Income i WHERE i.user = :user")
    BigDecimal calculateTotalIncome(@Param("user") User user);
}
