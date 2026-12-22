package com.pluralsight.northwind_traders_springboot.repository;

import com.pluralsight.northwind_traders_springboot.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.math.BigDecimal;


@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    // Search by name
    List<Product> findByNameIgnoreCase(String name);

    // Search by category
    List<Product> findByCategoryContainingIgnoreCase(String category);

    // Search by price
    List<Product> findByPrice(BigDecimal price);

    // Search below a given price
    List<Product> findByPriceLessThan(BigDecimal price);
}

