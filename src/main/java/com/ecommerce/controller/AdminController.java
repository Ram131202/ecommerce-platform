package com.ecommerce.controller;

import com.ecommerce.model.Product;
import com.ecommerce.service.ProductService;
import jakarta.validation.Valid; // NEW IMPORT
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult; // NEW IMPORT
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private ProductService productService;

    // 1. View all products and the Add/Edit form
    @GetMapping("/products")
    public String listProducts(Model model) {
        List<Product> products = productService.getAllProducts();
        model.addAttribute("products", products);
        
        // Ensure a product object is available for the form, preserving any validation failure data
        if (!model.containsAttribute("product")) {
            model.addAttribute("product", new Product());
        }
        
        return "admin/product-management";
    }

    // 2. Load product for editing (No change needed here)
    @GetMapping("/products/edit/{id}")
    public String editProduct(@PathVariable("id") Long id, Model model, RedirectAttributes redirectAttributes) {
        return productService.getProductById(id).map(product -> {
            model.addAttribute("product", product);
            model.addAttribute("products", productService.getAllProducts());
            return "admin/product-management";
        }).orElseGet(() -> {
            redirectAttributes.addFlashAttribute("errorMessage", "Product not found.");
            return "redirect:/admin/products";
        });
    }

    // 3. Save (Add or Update) product
    @PostMapping("/products/save")
    public String saveProduct(@ModelAttribute("product") @Valid Product product, // ADD @Valid
                              BindingResult bindingResult, // ADD BindingResult
                              RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            // If validation fails, use FlashAttributes to preserve errors and data during redirect
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.product", bindingResult);
            redirectAttributes.addFlashAttribute("product", product);
            return "redirect:/admin/products";
        }

        productService.saveProduct(product);
        redirectAttributes.addFlashAttribute("successMessage", "Product saved successfully!");
        return "redirect:/admin/products";
    }
}