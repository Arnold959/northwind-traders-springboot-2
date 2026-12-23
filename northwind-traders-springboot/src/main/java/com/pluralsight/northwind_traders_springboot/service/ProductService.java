package com.pluralsight.northwind_traders_springboot.service;

import com.pluralsight.northwind_traders_springboot.model.Product;
import com.pluralsight.northwind_traders_springboot.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.math.BigDecimal;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    // Constructor injection
    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    // Get all products
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    // Get a product by ID
    public Optional<Product> getProductById(Long id) {
        return productRepository.findById(id);
    }

    // Add a new product
    public Product addProduct(Product product) {

        // Validate the product before saving
        validateProduct(product);

        // Clear the ID to create a new product
        product.setProductId(null);

        return productRepository.save(product);
    }

    // Update an existing product
    public Product updateProduct(Long id, Product product) {

        // Validate the product before updating
        validateProduct(product);

        // Search for the existing product
        Optional<Product> existing = productRepository.findById(id);

        // Check whether the product exists
        if (existing.isPresent()) {

            Product existingProduct = existing.get();

            // Update the product details
            existingProduct.setName(product.getName());
            existingProduct.setCategory(product.getCategory());
            existingProduct.setPrice(product.getPrice());

            // Save the updated product
            return productRepository.save(existingProduct);
        }

        // Return null if the product does not exist
        return null;
    }

    // Delete a product by ID
    public boolean deleteProduct(Long id) {

        if (productRepository.existsById(id)) {
            productRepository.deleteById(id);
            return true;
        }

        return false;
    }
    // Validate product details
    private void validateProduct(Product product) {

        // Check if the product name is null or blank
        if (product.getName() == null ||
                product.getName().isBlank()) {

            throw new IllegalArgumentException(
                    "Product name cannot be blank."
            );
        }

        // Check if the price is missing or negative
        if (product.getPrice() == null ||
                product.getPrice().compareTo(BigDecimal.ZERO) < 0) {

            throw new IllegalArgumentException(
                    "Product price must be zero or greater."
            );
        }
    }
}
