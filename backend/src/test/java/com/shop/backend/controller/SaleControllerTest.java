package com.shop.backend.controller;

import com.shop.backend.dto.SaleItemRequest;
import com.shop.backend.dto.SaleRequest;
import com.shop.backend.model.Employee;
import com.shop.backend.model.Product;
import com.shop.backend.model.Sale;
import com.shop.backend.model.SaleItem;
import com.shop.backend.service.SaleService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SaleControllerTest {
    @Mock SaleService service;
    private SaleController controller;

    @BeforeEach
    void setup() { controller = new SaleController(service); }

    private Sale mockSaleResponse() {
        Sale sale = mock(Sale.class);
        Employee employee = mock(Employee.class);
        Product product = mock(Product.class);
        SaleItem item = mock(SaleItem.class);
        when(sale.getEmployee()).thenReturn(employee);
        when(employee.getName()).thenReturn("Mohammad");
        when(sale.getSaleItems()).thenReturn(List.of(item));
        when(item.getProduct()).thenReturn(product);
        when(product.getName()).thenReturn("Mouse");
        when(item.getQuantity()).thenReturn(2);
        when(item.getUnitPrice()).thenReturn(new BigDecimal("15.00"));
        when(item.getLineTotal()).thenReturn(new BigDecimal("30.00"));
        when(sale.getSubtotal()).thenReturn(new BigDecimal("30.00"));
        when(sale.getDiscountPercent()).thenReturn(new BigDecimal("15"));
        when(sale.getDiscountAmount()).thenReturn(new BigDecimal("4.50"));
        when(sale.getTotalAmount()).thenReturn(new BigDecimal("25.50"));
        return sale;
    }

    @Test
    void createSaleReturns201AndMapsInvoiceResponse() {
        Sale sale = mockSaleResponse();
        when(service.createSale(eq(1L), anyList(), eq(new BigDecimal("15"))))
                .thenReturn(sale);
        var response = controller.createSale(new SaleRequest(1L,
                List.of(new SaleItemRequest(2L, 2)), new BigDecimal("15")));
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals("Mohammad", response.getBody().employeeName());
        assertEquals(1, response.getBody().items().size());
        assertEquals(new BigDecimal("25.50"), response.getBody().totalAmount());
    }

    @Test
    void listSalesReturnsResponseDtos() {
        Sale sale = mockSaleResponse();
        when(service.getAllSales()).thenReturn(List.of(sale));
        var response = controller.getAllSales();
        assertEquals(1, response.getBody().size());
        assertEquals("Mouse", response.getBody().get(0).items().get(0).productName());
    }

    @Test
    void getSaleByIdReturnsDto() {
        Sale sale = mockSaleResponse();
        when(service.getSaleById(1L)).thenReturn(sale);
        var response = controller.getSaleById(1L);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(new BigDecimal("30.00"), response.getBody().subtotal());
    }
}
