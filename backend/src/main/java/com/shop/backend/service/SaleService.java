
package com.shop.backend.service;

import com.shop.backend.exception.ResourceNotFoundException;
import com.shop.backend.model.Employee;
import com.shop.backend.model.Product;
import com.shop.backend.model.Sale;
import com.shop.backend.model.SaleItem;
import com.shop.backend.repository.EmployeeRepository;
import com.shop.backend.repository.ProductRepository;
import com.shop.backend.repository.SaleRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class SaleService {

    private final SaleRepository saleRepository;
    private final ProductRepository productRepository;
    private final EmployeeRepository employeeRepository;

    public SaleService(
            SaleRepository saleRepository,
            ProductRepository productRepository,
            EmployeeRepository employeeRepository) {

        this.saleRepository = saleRepository;
        this.productRepository = productRepository;
        this.employeeRepository = employeeRepository;
    }

    public record SaleLine(Long productId, Integer quantity) {
    }

    @Transactional
    public Sale createSale(
            Long employeeId,
            List<SaleLine> lines,
            BigDecimal discountPercent) {

        if (employeeId == null) {
            throw new IllegalArgumentException("Employee is required");
        }

        if (lines == null || lines.isEmpty()) {
            throw new IllegalArgumentException(
                    "Sale must contain products"
            );
        }

        if (discountPercent == null
                || discountPercent.compareTo(BigDecimal.ZERO) < 0
                || discountPercent.compareTo(new BigDecimal("50")) > 0) {

            throw new IllegalArgumentException(
                    "Discount must be between 0 and 50 percent"
            );
        }

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Employee not found: " + employeeId
                        ));

        if (!Boolean.TRUE.equals(employee.getActive())) {
            throw new IllegalArgumentException("Employee is inactive");
        }

        Sale sale = new Sale();
        sale.setEmployee(employee);
        sale.setDiscountPercent(discountPercent);

        BigDecimal subtotal = BigDecimal.ZERO;
        Set<Long> usedProductIds = new HashSet<>();

        for (SaleLine line : lines) {

            if (line == null
                    || line.productId() == null
                    || line.quantity() == null
                    || line.quantity() <= 0) {

                throw new IllegalArgumentException("Invalid sale item");
            }

            if (!usedProductIds.add(line.productId())) {
                throw new IllegalArgumentException(
                        "Product cannot be repeated in the same invoice"
                );
            }

            Product product = productRepository.findById(line.productId())
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Product not found: " + line.productId()
                            ));

            if (!Boolean.TRUE.equals(product.getActive())) {
                throw new IllegalArgumentException("Product is inactive");
            }

            if (product.getQuantity() < line.quantity()) {
                throw new IllegalArgumentException(
                        "Insufficient stock for: " + product.getName()
                );
            }

            BigDecimal lineTotal = product.getPrice()
                    .multiply(BigDecimal.valueOf(line.quantity()))
                    .setScale(2, RoundingMode.HALF_UP);

            SaleItem item = new SaleItem();

            item.setProduct(product);
            item.setQuantity(line.quantity());
            item.setUnitPrice(product.getPrice());
            item.setLineTotal(lineTotal);

            sale.addSaleItem(item);

            subtotal = subtotal.add(lineTotal);

            product.setQuantity(
                    product.getQuantity() - line.quantity()
            );
        }

        BigDecimal discountAmount = subtotal
                .multiply(discountPercent)
                .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);

        BigDecimal totalAmount = subtotal.subtract(discountAmount);

        sale.setSubtotal(subtotal);
        sale.setDiscountAmount(discountAmount);
        sale.setTotalAmount(totalAmount);

        return saleRepository.save(sale);
    }

    @Transactional(readOnly = true)
    public List<Sale> getAllSales() {
        return saleRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Sale getSaleById(Long id) {
        return saleRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Sale not found: " + id
                        ));
    }
}
