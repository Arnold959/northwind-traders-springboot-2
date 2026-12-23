
package com.pluralsight.northwind_traders_springboot.service;

import com.pluralsight.northwind_traders_springboot.model.Product;
import com.pluralsight.northwind_traders_springboot.repository.ProductRepository;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;
import java.lang.reflect.Proxy;

import static org.junit.jupiter.api.Assertions.*;

class ProductServiceTest {

    // No repository needed for validation tests
    private final ProductService service =
            new ProductService(null);

    // Test 1: Reject an empty product name
    @Test
    void addProductWithEmptyName() {

        Product product = new Product(
                "", "Beverages", new BigDecimal("10.00")
        );

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> service.addProduct(product)
        );

        assertEquals(
                "Product name cannot be blank.",
                exception.getMessage()
        );
    }

    // Test 2: Reject a name containing only spaces
    @Test
    void addProductWithBlankName() {

        Product product = new Product(
                "   ", "Beverages", new BigDecimal("10.00")
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.addProduct(product)
        );
    }

    // Test 3: Reject a null product name
    @Test
    void addProductWithNullName() {

        Product product = new Product(
                null, "Beverages", new BigDecimal("10.00")
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.addProduct(product)
        );
    }

    // Test 4: Reject a negative price
    @Test
    void addProductWithNegativePrice() {

        Product product = new Product(
                "Coffee", "Beverages", new BigDecimal("-5.00")
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.addProduct(product)
        );
    }

    // Test 5: Reject an invalid name when updating
    @Test
    void updateProductWithEmptyName() {

        Product product = new Product(
                "", "Beverages", new BigDecimal("15.00")
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.updateProduct(1L, product)
        );
    }

    // Test 6: Reject a negative price when updating
    @Test
    void updateProductWithNegativePrice() {

        Product product = new Product(
                "Coffee", "Beverages", new BigDecimal("-10.00")
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.updateProduct(1L, product)
        );
    }

    // Test 7: Reject a missing price
    @Test
    void addProductWithNullPrice() {

        Product product = new Product(
                "Coffee", "Beverages", null
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.addProduct(product)
        );
    }

    // Test 8: Reject a missing price when updating
    @Test
    void updateProductWithNullPrice() {

        Product product = new Product(
                "Coffee", "Beverages", null
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.updateProduct(1L, product)
        );
    }

    // Test 9: Retrieve a nonexistent product
    @Test
    void getProductByIdNotFound() {

        Map<Long, Product> products = new HashMap<>();

        ProductService fakeService = createFakeService(products);

        Optional<Product> result =
                fakeService.getProductById(999L);

        assertTrue(result.isEmpty());
    }

    // Test 10: Add a valid product
    @Test
    void addValidProduct() {

        Map<Long, Product> products = new HashMap<>();

        ProductService fakeService = createFakeService(products);

        Product product = new Product(
                "Coffee", "Beverages", new BigDecimal("10.00")
        );

        // An existing ID should be cleared by addProduct()
        product.setProductId(99L);

        Product result = fakeService.addProduct(product);

        assertEquals("Coffee", result.getName());
        assertEquals(new BigDecimal("10.00"), result.getPrice());
        assertEquals(Long.valueOf(1), result.getProductId());
        assertTrue(products.containsKey(1L));
    }

    // Test 11: Retrieve all products
    @Test
    void getAllProducts() {

        Map<Long, Product> products = new HashMap<>();

        Product product = new Product(
                "Tea", "Beverages", new BigDecimal("5.00")
        );

        product.setProductId(1L);
        products.put(1L, product);

        ProductService fakeService = createFakeService(products);

        List<Product> result = fakeService.getAllProducts();

        assertEquals(1, result.size());
        assertEquals("Tea", result.get(0).getName());
    }

    // Test 12: Update an existing product
    @Test
    void updateExistingProduct() {

        Map<Long, Product> products = new HashMap<>();

        // Original product
        Product original = new Product(
                "Tea", "Beverages", new BigDecimal("5.00")
        );

        original.setProductId(1L);
        products.put(1L, original);

        ProductService fakeService = createFakeService(products);

        // Updated product details
        Product updated = new Product(
                "Green Tea", "Drinks", new BigDecimal("8.00")
        );

        Product result = fakeService.updateProduct(1L, updated);

        assertNotNull(result);
        assertEquals("Green Tea", result.getName());
        assertEquals("Drinks", result.getCategory());
        assertEquals(new BigDecimal("8.00"), result.getPrice());
        assertEquals(Long.valueOf(1), result.getProductId());
        assertEquals("Green Tea", products.get(1L).getName());
    }

    // Create a fake repository without connecting to MySQL
    private ProductService createFakeService(
            Map<Long, Product> products) {

        ProductRepository repository =
                (ProductRepository) Proxy.newProxyInstance(
                        ProductRepository.class.getClassLoader(),
                        new Class[]{ProductRepository.class},

                        (proxy, method, args) -> {

                            switch (method.getName()) {

                                case "findAll":
                                    return new ArrayList<>(
                                            products.values()
                                    );

                                case "findById":
                                    return Optional.ofNullable(
                                            products.get(args[0])
                                    );

                                case "save":
                                    Product product =
                                            (Product) args[0];

                                    if (product.getProductId() == null) {
                                        product.setProductId(1L);
                                    }

                                    products.put(
                                            product.getProductId(),
                                            product
                                    );

                                    return product;

                                default:
                                    throw new UnsupportedOperationException(
                                            method.getName()
                                    );
                            }
                        }
                );

        return new ProductService(repository);
    }
}