
package com.shop.backend.service;

import com.shop.backend.exception.ResourceNotFoundException;
import com.shop.backend.model.Product;
import com.shop.backend.repository.ProductRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Transactional
    public Product addProduct(String name, BigDecimal price, Integer quantity) {
        validateProduct(name, price);

        if (quantity == null || quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative");
        }

        Product product = new Product();
        product.setName(name.trim());
        product.setPrice(price);
        product.setQuantity(quantity);
        product.setActive(true);

        return productRepository.save(product);
    }

    @Transactional(readOnly = true)
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Product not found: " + id
                        ));
    }

    @Transactional
    public Product updateProduct(Long id, String name, BigDecimal price) {
        validateProduct(name, price);

        Product product = getProductById(id);

        product.setName(name.trim());
        product.setPrice(price);

        return productRepository.save(product);
    }

    @Transactional
    public Product updateQuantity(Long id, Integer change) {
        if (change == null) {
            throw new IllegalArgumentException(
                    "Quantity change is required"
            );
        }

        Product product = getProductById(id);

        int newQuantity = Math.addExact(product.getQuantity(), change);

        if (newQuantity < 0) {
            throw new IllegalArgumentException("Insufficient stock");
        }

        product.setQuantity(newQuantity);

        return productRepository.save(product);
    }

    @Transactional
    public Product deactivateProduct(Long id) {
        Product product = getProductById(id);

        product.setActive(false);

        return productRepository.save(product);
    }

    @Transactional
    public Product activateProduct(Long id) {
        Product product = getProductById(id);

        product.setActive(true);

        return productRepository.save(product);
    }

    private void validateProduct(String name, BigDecimal price) {
        if (name == null || name.isBlank() || name.length() > 100) {
            throw new IllegalArgumentException("Invalid product name");
        }

        if (price == null
                || price.compareTo(BigDecimal.ZERO) < 0
                || price.scale() > 2
                || price.precision() - price.scale() > 8) {

            throw new IllegalArgumentException("Invalid product price");
        }
    }
}
