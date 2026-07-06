package com.budgetmanager.repository;

import com.budgetmanager.entity.Category;
import com.budgetmanager.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
    List<Category> findByUser(User user);

    @Query("SELECT c FROM Category c WHERE c.user = :user OR c.user IS NULL")
    List<Category> findByUserOrUserIsNull(@Param("user") User user);

    @Query("SELECT c FROM Category c WHERE c.type = :type AND (c.user = :user OR c.user IS NULL)")
    List<Category> findByTypeAndUserOrUserIsNull(@Param("type") String type, @Param("user") User user);
}

