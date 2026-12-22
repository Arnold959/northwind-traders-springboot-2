package com.pluralsight.northwind_traders_springboot.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "products")
public class Product {

    // Map to the database primary key
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ProductID")
    private Long productId;

    // Map to the existing product name column
    @Column(name = "ProductName")
    private String name;

    // Use the additional category column for this exercise
    @Column(name = "category")
    private String category;

    // Map to the existing unit price column
    @Column(name = "UnitPrice")
    private BigDecimal price;

    // Default constructor
    public Product() {
    }

    // Parameterized constructor
    public Product(String name, String category, BigDecimal price) {
        this.name = name;
        this.category = category;
        this.price = price;
    }

    // Getters and setters

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }
}