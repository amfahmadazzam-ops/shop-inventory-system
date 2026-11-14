
package com.shop.backend.controller;

import com.shop.backend.dto.*;
import com.shop.backend.model.Sale;
import com.shop.backend.model.SaleItem;
import com.shop.backend.service.SaleService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sales")
public class SaleController {

    private final SaleService saleService;

    public SaleController(SaleService saleService) {
        this.saleService = saleService;
    }

    @PostMapping
    public ResponseEntity<SaleResponse> createSale(
            @Valid @RequestBody SaleRequest request) {

        List<SaleService.SaleLine> lines = request.items()
                .stream()
                .map(item -> new SaleService.SaleLine(
                        item.productId(),
                        item.quantity()
                ))
                .toList();

        Sale sale = saleService.createSale(
                request.employeeId(),
                lines,
                request.discountPercent()
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(toResponse(sale));
    }

    @GetMapping
    public ResponseEntity<List<SaleResponse>> getAllSales() {

        List<SaleResponse> sales = saleService.getAllSales()
                .stream()
                .map(this::toResponse)
                .toList();

        return ResponseEntity.ok(sales);
    }

    @GetMapping("/{id}")
    public ResponseEntity<SaleResponse> getSaleById(
            @PathVariable Long id) {

        Sale sale = saleService.getSaleById(id);

        return ResponseEntity.ok(toResponse(sale));
    }

    private SaleResponse toResponse(Sale sale) {

        List<SaleItemResponse> items = sale.getSaleItems()
                .stream()
                .map(this::toItemResponse)
                .toList();

        return new SaleResponse(
                sale.getId(),
                sale.getEmployee().getId(),
                sale.getEmployee().getName(),
                sale.getSaleDate(),
                items,
                sale.getSubtotal(),
                sale.getDiscountPercent(),
                sale.getDiscountAmount(),
                sale.getTotalAmount()
        );
    }

    private SaleItemResponse toItemResponse(SaleItem item) {

        return new SaleItemResponse(
                item.getId(),
                item.getProduct().getId(),
                item.getProduct().getName(),
                item.getQuantity(),
                item.getUnitPrice(),
                item.getLineTotal()
        );
    }
}
