package com.ecommerce.controller;

import com.ecommerce.service.ProductService;
import com.ecommerce.service.ShoppingCart;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ViewController {
    
    @Autowired private ProductService productService;
    @Autowired private ShoppingCart shoppingCart;

    @GetMapping("/")
    public String home(Model model) {
        // Data for the catalog view
        model.addAttribute("products", productService.getAllProducts());
        // Data for the navigation bar
        model.addAttribute("cartItemCount", shoppingCart.getItemCount());
        return "products"; 
    }
    
    // Explicit mappings for security-related pages
    @GetMapping("/login")
    public String login() {
        return "login";
    }
    
    // The previous @GetMapping("/register") and @GetMapping("/admin/products") 
    // methods have been removed to resolve mapping conflicts.
}