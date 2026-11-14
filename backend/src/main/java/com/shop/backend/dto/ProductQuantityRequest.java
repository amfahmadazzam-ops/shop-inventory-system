
package com.shop.backend.dto;

import jakarta.validation.constraints.NotNull;

public record ProductQuantityRequest(

        @NotNull(message = "Quantity change is required")
        Integer change

) {}
