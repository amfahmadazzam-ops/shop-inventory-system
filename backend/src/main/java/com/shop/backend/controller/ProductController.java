
package com.shop.backend.controller;

import com.shop.backend.dto.*;
import com.shop.backend.model.Product;
import com.shop.backend.service.ProductService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping
    public ResponseEntity<ProductResponse> addProduct(
            @Valid @RequestBody ProductRequest request) {

        Product product = productService.addProduct(
                request.name(),
                request.price(),
                request.quantity()
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(toResponse(product));
    }

    @GetMapping
    public ResponseEntity<List<ProductResponse>> getAllProducts() {

        List<ProductResponse> products = productService.getAllProducts()
                .stream()
                .map(this::toResponse)
                .toList();

        return ResponseEntity.ok(products);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getProductById(
            @PathVariable Long id) {

        Product product = productService.getProductById(id);

        return ResponseEntity.ok(toResponse(product));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductUpdateRequest request) {

        Product product = productService.updateProduct(
                id,
                request.name(),
                request.price()
        );

        return ResponseEntity.ok(toResponse(product));
    }

    @PatchMapping("/{id}/quantity")
    public ResponseEntity<ProductResponse> updateQuantity(
            @PathVariable Long id,
            @Valid @RequestBody ProductQuantityRequest request) {

        Product product = productService.updateQuantity(
                id,
                request.change()
        );

        return ResponseEntity.ok(toResponse(product));
    }

    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<ProductResponse> deactivateProduct(
            @PathVariable Long id) {

        Product product = productService.deactivateProduct(id);

        return ResponseEntity.ok(toResponse(product));
    }

    @PatchMapping("/{id}/activate")
    public ResponseEntity<ProductResponse> activateProduct(
            @PathVariable Long id) {

        Product product = productService.activateProduct(id);

        return ResponseEntity.ok(toResponse(product));
    }

    private ProductResponse toResponse(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getPrice(),
                product.getQuantity(),
                product.getActive()
        );
    }
}
