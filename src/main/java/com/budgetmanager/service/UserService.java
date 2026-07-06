package com.budgetmanager.service;

import com.budgetmanager.dto.UserRegistrationDto;
import com.budgetmanager.entity.User;

public interface UserService {
    void registerUser(UserRegistrationDto registrationDto);
    User findByUsername(String username);
    User getCurrentUser();
}
