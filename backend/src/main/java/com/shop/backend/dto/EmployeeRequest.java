
package com.shop.backend.dto;

import jakarta.validation.constraints.*;

public record EmployeeRequest(

        @NotBlank(message = "Employee name is required")
        @Size(max = 100)
        String name,

        @Size(max = 20)
        String phone

) {}
