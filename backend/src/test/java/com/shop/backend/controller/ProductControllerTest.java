package com.shop.backend.controller;

import com.shop.backend.dto.ProductQuantityRequest;
import com.shop.backend.dto.ProductRequest;
import com.shop.backend.dto.ProductUpdateRequest;
import com.shop.backend.model.Product;
import com.shop.backend.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductControllerTest {
    @Mock ProductService service;
    private ProductController controller;

    @BeforeEach
    void setup() { controller = new ProductController(service); }

    private Product product() {
        Product p = new Product();
        p.setName("Mouse");
        p.setPrice(new BigDecimal("15.00"));
        p.setQuantity(10);
        p.setActive(true);
        return p;
    }

    @Test
    void addProductReturns201() {
        when(service.addProduct(eq("Mouse"), eq(new BigDecimal("15.00")), eq(10)))
                .thenReturn(product());
        ResponseEntity<?> response = controller.addProduct(
                new ProductRequest("Mouse", new BigDecimal("15.00"), 10));
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
    }

    @Test
    void listProductsMapsEntityToDto() {
        when(service.getAllProducts()).thenReturn(List.of(product()));
        var body = controller.getAllProducts().getBody();
        assertNotNull(body);
        assertEquals("Mouse", body.get(0).name());
    }

    @Test
    void getOneProductMapsEntityToDto() {
        when(service.getProductById(1L)).thenReturn(product());
        assertEquals(10, controller.getProductById(1L).getBody().quantity());
    }

    @Test
    void updateProductUsesService() {
        when(service.updateProduct(1L, "Mouse", new BigDecimal("20.00"))).thenReturn(product());
        assertEquals(HttpStatus.OK, controller.updateProduct(1L,
                new ProductUpdateRequest("Mouse", new BigDecimal("20.00"))).getStatusCode());
    }

    @Test
    void updateStockUsesService() {
        when(service.updateQuantity(1L, -2)).thenReturn(product());
        assertEquals(HttpStatus.OK,
                controller.updateQuantity(1L, new ProductQuantityRequest(-2)).getStatusCode());
    }

    @Test
    void deactivateUsesService() {
        when(service.deactivateProduct(1L)).thenReturn(product());
        assertEquals(HttpStatus.OK, controller.deactivateProduct(1L).getStatusCode());
    }

    @Test
    void activateUsesService() {
        when(service.activateProduct(1L)).thenReturn(product());
        assertEquals(HttpStatus.OK, controller.activateProduct(1L).getStatusCode());
    }
}
