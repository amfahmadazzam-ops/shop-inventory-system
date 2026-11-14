
package com.shop.backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;

public record SaleRequest(

        @NotNull(message = "Employee ID is required")
        @Positive
        Long employeeId,

        @NotEmpty(message = "Invoice must contain at least one product")
        @Valid
        List<@NotNull SaleItemRequest> items,

        @NotNull(message = "Discount is required")
        @DecimalMin("0.00")
        @DecimalMax("50.00")
        @Digits(integer = 2, fraction = 2)
        BigDecimal discountPercent

) {}
