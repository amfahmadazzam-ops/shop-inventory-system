
package com.shop.backend.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ProductUpdateRequest(

        @NotBlank(message = "Product name is required")
        @Size(max = 100)
        String name,

        @NotNull(message = "Price is required")
        @DecimalMin("0.00")
        @Digits(integer = 8, fraction = 2)
        BigDecimal price

) {}
