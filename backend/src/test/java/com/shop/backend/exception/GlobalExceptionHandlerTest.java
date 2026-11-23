package com.shop.backend.exception;

import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GlobalExceptionHandlerTest {
    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void notFoundProduces404AndMessage() {
        var result = handler.handleNotFound(new ResourceNotFoundException("Product not found: 999"));
        assertEquals(HttpStatus.NOT_FOUND, result.getStatusCode());
        assertEquals("Product not found: 999", result.getBody().get("message"));
    }

    @Test
    void businessErrorProduces400() {
        var result = handler.handleIllegalArgument(new IllegalArgumentException("Insufficient stock"));
        assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
        assertEquals("Insufficient stock", result.getBody().get("message"));
    }

    @Test
    void jsonUnreadableProduces400WithoutLeakingInput() {
        var result = handler.handleInvalidJson(mock(HttpMessageNotReadableException.class));
        assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
        assertEquals("Invalid JSON request body", result.getBody().get("message"));
    }

    @Test
    void invalidPathVariableProduces400() {
        var ex = mock(MethodArgumentTypeMismatchException.class);
        when(ex.getName()).thenReturn("id");
        var result = handler.handleTypeMismatch(ex);
        assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
        assertTrue(result.getBody().get("message").toString().contains("id"));
    }

    @Test
    void databaseConstraintProduces409() {
        var result = handler.handleDatabaseConflict(new DataIntegrityViolationException("db"));
        assertEquals(HttpStatus.CONFLICT, result.getStatusCode());
    }

    @Test
    void dtoValidationReturnsFieldErrorMap() {
        var ex = mock(MethodArgumentNotValidException.class);
        var binding = mock(BindingResult.class);
        when(ex.getBindingResult()).thenReturn(binding);
        when(binding.getFieldErrors()).thenReturn(List.of(
                new FieldError("productRequest", "name", "Product name is required"),
                new FieldError("productRequest", "quantity", "must be greater than or equal to 0")));
        var result = handler.handleValidation(ex);
        assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
        assertEquals("Validation Failed", result.getBody().get("error"));
        @SuppressWarnings("unchecked")
        Map<String,String> fields = (Map<String,String>) result.getBody().get("fields");
        assertTrue(fields.containsKey("name"));
        assertTrue(fields.containsKey("quantity"));
    }
}
