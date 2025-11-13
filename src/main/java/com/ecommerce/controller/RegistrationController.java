package com.ecommerce.controller;

import com.ecommerce.model.User;
import com.ecommerce.service.UserService;
import jakarta.validation.Valid; // NEW IMPORT
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult; // NEW IMPORT
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/register")
public class RegistrationController {

    @Autowired
    private UserService userService;

    @GetMapping
    public String showRegistrationForm(Model model) {
        if (!model.containsAttribute("user")) { // Only add new User if not coming from a validation error
            model.addAttribute("user", new User());
        }
        return "register";
    }

    @PostMapping
    public String registerUser(@ModelAttribute("user") @Valid User user, // ADD @Valid
                               BindingResult bindingResult, // ADD BindingResult
                               RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            // If validation fails, add errors to model (via flash attributes) and return to the form
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.user", bindingResult);
            redirectAttributes.addFlashAttribute("user", user); // Keep submitted data
            return "redirect:/register";
        }
        
        try {
            userService.registerNewUser(user);
            redirectAttributes.addFlashAttribute("successMessage", "Registration successful! Please log in.");
            return "redirect:/login";

        } catch (IllegalStateException e) {
            // Handle unique username conflict error
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            redirectAttributes.addFlashAttribute("user", user);
            return "redirect:/register";
        }
    }
}