package com.ecommerce.service;

import com.ecommerce.dto.CartItem;
import com.ecommerce.model.Product;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@Component
@SessionScope
public class ShoppingCart {

    private final Map<Long, CartItem> items = new HashMap<>();

    @Autowired
    private ProductService productService;

    public void addItem(Long productId, int quantity) {
        if (items.containsKey(productId)) {
            CartItem item = items.get(productId);
            item.setQuantity(item.getQuantity() + quantity);
        } else {
            Product product = productService.getProductById(productId)
                    .orElseThrow(() -> new RuntimeException("Product not found"));
            
            CartItem newItem = new CartItem(
                    product.getId(),
                    product.getName(),
                    product.getPrice(),
                    quantity
            );
            items.put(productId, newItem);
        }
    }

    public void removeItem(Long productId) {
        items.remove(productId);
    }

    public Map<Long, CartItem> getItems() {
        return items;
    }

    public BigDecimal getTotal() {
        return items.values().stream()
                .map(CartItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    public int getItemCount() {
        return items.values().stream().mapToInt(CartItem::getQuantity).sum();
    }
    
    public void clearCart() {
        items.clear();
    }
}