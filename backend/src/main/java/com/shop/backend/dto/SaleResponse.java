
package com.shop.backend.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record SaleResponse(

        Long id,
        Long employeeId,
        String employeeName,
        LocalDateTime saleDate,
        List<SaleItemResponse> items,
        BigDecimal subtotal,
        BigDecimal discountPercent,
        BigDecimal discountAmount,
        BigDecimal totalAmount

) {}
