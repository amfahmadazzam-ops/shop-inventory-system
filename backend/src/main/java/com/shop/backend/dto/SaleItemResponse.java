
package com.shop.backend.dto;

import java.math.BigDecimal;

public record SaleItemResponse(

        Long id,
        Long productId,
        String productName,
        Integer quantity,
        BigDecimal unitPrice,
        BigDecimal lineTotal

) {}
