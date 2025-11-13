package com.ecommerce.service;

import com.ecommerce.dto.CartItem;
import com.ecommerce.model.*;
import com.ecommerce.repository.OrderRepository;
import com.ecommerce.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class OrderService {
    @Autowired private OrderRepository orderRepository;
    @Autowired private ProductRepository productRepository;
    @Autowired private ShoppingCart shoppingCart; 

    /**
     * Creates a new Order, updates product stock, and clears the cart.
     * The @Transactional annotation ensures all database operations are treated as a single atomic unit.
     */
    @Transactional
    public Order createOrder(User user, String shippingAddress) {
        Map<Long, CartItem> items = shoppingCart.getItems();
        if (items.isEmpty()) {
            throw new IllegalStateException("Cannot create order: The cart is empty.");
        }

        Order order = new Order();
        order.setUser(user);
        order.setOrderDate(LocalDateTime.now());
        order.setStatus(OrderStatus.PENDING);
        order.setShippingAddress(shippingAddress);
        order.setTotalAmount(shoppingCart.getTotal());

        List<OrderItem> orderItems = new ArrayList<>();

        for (CartItem cartItem : items.values()) {
            Product product = productRepository.findById(cartItem.getProductId())
                    .orElseThrow(() -> new RuntimeException("Product not found: " + cartItem.getProductId()));

            // Inventory check
            if (product.getStockQuantity() < cartItem.getQuantity()) {
                throw new IllegalStateException("Insufficient stock for product: " + product.getName());
            }

            // Update Stock
            product.setStockQuantity(product.getStockQuantity() - cartItem.getQuantity());
            productRepository.save(product);

            // Create OrderItem
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(product);
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setUnitPrice(cartItem.getPrice()); // Capture price at sale time
            
            orderItems.add(orderItem);
        }

        order.setItems(orderItems);
        Order savedOrder = orderRepository.save(order);
        
        // Clear the cart only after a successful transaction
        shoppingCart.clearCart(); 

        return savedOrder;
    }
}