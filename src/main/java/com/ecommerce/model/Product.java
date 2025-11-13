package com.ecommerce.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;

@Entity
@Data
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotEmpty(message = "Product name is required.")
    private String name;
    
    @NotEmpty(message = "Description is required.")
    private String description;
    
    @NotNull(message = "Price is required.")
    @Min(value = 0, message = "Price cannot be negative.")
    private BigDecimal price;
    
    @Min(value = 0, message = "Stock quantity cannot be negative.")
    private int stockQuantity;
}