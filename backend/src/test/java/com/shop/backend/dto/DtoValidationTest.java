package com.shop.backend.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class DtoValidationTest {
    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void initValidator() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void closeValidator() { factory.close(); }

    private <T> boolean invalidField(T dto, String name) {
        Set<ConstraintViolation<T>> violations = validator.validate(dto);
        return violations.stream().anyMatch(v ->
                v.getPropertyPath().toString().contains(name));
    }

    @Test
    void validProductRequest() {
        assertTrue(validator.validate(new ProductRequest("Mouse", new BigDecimal("15.00"), 0)).isEmpty());
    }

    @Test
    void blankProductNameRejected() {
        assertTrue(invalidField(new ProductRequest("  ", BigDecimal.ONE, 1), "name"));
    }

    @Test
    void missingPriceRejected() {
        assertTrue(invalidField(new ProductRequest("Mouse", null, 1), "price"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"-0.01", "0.001", "100000000.00"})
    void invalidProductPriceRejected(String price) {
        assertTrue(invalidField(new ProductRequest("Mouse", new BigDecimal(price), 1), "price"));
    }

    @Test
    void negativeProductQuantityRejected() {
        assertTrue(invalidField(new ProductRequest("Mouse", BigDecimal.ONE, -1), "quantity"));
    }

    @Test
    void editRequestWithoutNameRejected() {
        assertTrue(invalidField(new ProductUpdateRequest("", BigDecimal.ONE), "name"));
    }

    @Test
    void quantityChangeCanBeNegativeButNotNull() {
        assertTrue(validator.validate(new ProductQuantityRequest(-5)).isEmpty());
        assertTrue(invalidField(new ProductQuantityRequest(null), "change"));
    }

    @Test
    void employeeNameAndPhoneBoundaries() {
        assertTrue(validator.validate(new EmployeeRequest("A".repeat(100), "1".repeat(20))).isEmpty());
        assertTrue(invalidField(new EmployeeRequest("A".repeat(101), "123"), "name"));
        assertTrue(invalidField(new EmployeeRequest("Ahmad", "1".repeat(21)), "phone"));
    }

    @Test
    void positiveSaleItemQuantityAndIdRequired() {
        assertTrue(validator.validate(new SaleItemRequest(1L, 1)).isEmpty());
        assertTrue(invalidField(new SaleItemRequest(1L, 0), "quantity"));
        assertTrue(invalidField(new SaleItemRequest(0L, 1), "productId"));
    }

    @Test
    void emptyItemsOrNullEmployeeRejected() {
        assertTrue(invalidField(new SaleRequest(1L, List.of(), BigDecimal.ZERO), "items"));
        assertTrue(invalidField(new SaleRequest(null,
                List.of(new SaleItemRequest(1L, 1)), BigDecimal.ZERO), "employeeId"));
    }

    @Test
    void nestedSaleItemValidationWorks() {
        SaleRequest dto = new SaleRequest(1L,
                List.of(new SaleItemRequest(1L, -1)), BigDecimal.ZERO);
        assertTrue(invalidField(dto, "quantity"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"-0.01", "50.01", "10.123"})
    void invalidDiscountRejected(String discount) {
        SaleRequest dto = new SaleRequest(1L,
                List.of(new SaleItemRequest(1L, 1)), new BigDecimal(discount));
        assertTrue(invalidField(dto, "discountPercent"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"0.00", "15.00", "50.00"})
    void validDiscountBoundariesAccepted(String discount) {
        SaleRequest dto = new SaleRequest(1L,
                List.of(new SaleItemRequest(1L, 1)), new BigDecimal(discount));
        assertTrue(validator.validate(dto).isEmpty());
    }
}
