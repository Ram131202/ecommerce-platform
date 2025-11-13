package com.ecommerce.controller;

import com.ecommerce.model.Order;
import com.ecommerce.model.User;
import com.ecommerce.repository.UserRepository;
import com.ecommerce.service.OrderService;
import com.ecommerce.service.ShoppingCart;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;

@Controller
@RequestMapping("/cart")
public class CartController {
    
    @Autowired private ShoppingCart shoppingCart;
    @Autowired private OrderService orderService;
    @Autowired private UserRepository userRepository;

    @GetMapping
    public String viewCart(Model model) {
        model.addAttribute("cartItems", shoppingCart.getItems().values());
        model.addAttribute("cartTotal", shoppingCart.getTotal());
        return "cart";
    }

    @PostMapping("/add")
    public String addToCart(@RequestParam("productId") Long productId, 
                            @RequestParam(value = "quantity", defaultValue = "1") int quantity) {
        if (quantity < 1) quantity = 1;
        shoppingCart.addItem(productId, quantity);
        return "redirect:/cart";
    }

    @PostMapping("/remove")
    public String removeFromCart(@RequestParam("productId") Long productId) {
        shoppingCart.removeItem(productId);
        return "redirect:/cart";
    }
    
    @PostMapping("/checkout")
    public String processCheckout(@RequestParam("shippingAddress") String shippingAddress, Principal principal, Model model) {
        try {
            // Get the currently authenticated user's username
            String username = principal.getName();
            User user = userRepository.findByUsername(username)
                            .orElseThrow(() -> new RuntimeException("Authenticated user not found."));

            // Execute the transactional order creation
            Order order = orderService.createOrder(user, shippingAddress);
            model.addAttribute("orderId", order.getId());
            
            return "order-confirmation";
            
        } catch (IllegalStateException e) {
            // Handle business errors (e.g., Insufficient stock)
            model.addAttribute("error", e.getMessage());
            model.addAttribute("cartItems", shoppingCart.getItems().values());
            model.addAttribute("cartTotal", shoppingCart.getTotal());
            return "cart"; // Redirect back to cart with error message
        }
    }
}