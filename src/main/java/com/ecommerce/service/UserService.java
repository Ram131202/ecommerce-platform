package com.ecommerce.service;

import com.ecommerce.model.User;
import com.ecommerce.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public User registerNewUser(User user) throws IllegalStateException {
        // 1. Check for existing user
        if (userRepository.findByUsername(user.getUsername()).isPresent()) {
            throw new IllegalStateException("Username is already taken.");
        }

        // 2. Hash the password
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        
        // 3. Set the default role
        if (user.getRole() == null || user.getRole().isEmpty()) {
            user.setRole("CUSTOMER"); 
        }

        // 4. Save the new user
        return userRepository.save(user);
    }
}