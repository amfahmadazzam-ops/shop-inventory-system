package com.shop.backend.service;

import com.shop.backend.exception.ResourceNotFoundException;
import com.shop.backend.model.Employee;
import com.shop.backend.model.Product;
import com.shop.backend.model.Sale;
import com.shop.backend.repository.EmployeeRepository;
import com.shop.backend.repository.ProductRepository;
import com.shop.backend.repository.SaleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SaleServiceTest {
    @Mock SaleRepository saleRepository;
    @Mock ProductRepository productRepository;
    @Mock EmployeeRepository employeeRepository;
    private SaleService service;

    @BeforeEach
    void setUp() {
        service = new SaleService(saleRepository, productRepository, employeeRepository);
    }

    private Employee employee(boolean active) {
        Employee e = new Employee();
        e.setName("Mohammad");
        e.setActive(active);
        return e;
    }

    private Product product(String name, String price, int quantity, boolean active) {
        Product p = new Product();
        p.setName(name);
        p.setPrice(new BigDecimal(price));
        p.setQuantity(quantity);
        p.setActive(active);
        return p;
    }

    private void readyEmployee() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee(true)));
    }

    private void savedSaleIsReturned() {
        when(saleRepository.save(any(Sale.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    private SaleService.SaleLine line(long id, Integer quantity) {
        return new SaleService.SaleLine(id, quantity);
    }

    private void assertMoney(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual));
    }

    @Test
    void singleProductSaleComputesTotalsAndReducesStock() {
        readyEmployee();
        Product mouse = product("Mouse", "15.00", 20, true);
        when(productRepository.findById(2L)).thenReturn(Optional.of(mouse));
        savedSaleIsReturned();
        Sale sale = service.createSale(1L, List.of(line(2L, 2)), new BigDecimal("15"));
        assertMoney("30.00", sale.getSubtotal());
        assertMoney("4.50", sale.getDiscountAmount());
        assertMoney("25.50", sale.getTotalAmount());
        assertEquals(18, mouse.getQuantity());
        assertEquals(1, sale.getSaleItems().size());
        verify(saleRepository).save(sale);
    }

    @Test
    void multipleProductsInOneInvoice() {
        readyEmployee();
        Product mouse = product("Mouse", "15.01", 18, true);
        Product keyboard = product("Keyboard", "25.00", 10, true);
        when(productRepository.findById(2L)).thenReturn(Optional.of(mouse));
        when(productRepository.findById(3L)).thenReturn(Optional.of(keyboard));
        savedSaleIsReturned();
        Sale sale = service.createSale(1L, List.of(line(2L, 2), line(3L, 1)),
                new BigDecimal("15"));
        assertMoney("55.02", sale.getSubtotal());
        assertMoney("8.25", sale.getDiscountAmount());
        assertMoney("46.77", sale.getTotalAmount());
        assertAll(() -> assertEquals(16, mouse.getQuantity()),
                () -> assertEquals(9, keyboard.getQuantity()),
                () -> assertEquals(2, sale.getSaleItems().size()));
    }

    @Test
    void zeroPercentDiscountIsAccepted() {
        readyEmployee();
        when(productRepository.findById(2L))
                .thenReturn(Optional.of(product("Mouse", "10.00", 10, true)));
        savedSaleIsReturned();
        Sale sale = service.createSale(1L, List.of(line(2L, 1)), BigDecimal.ZERO);
        assertMoney("0.00", sale.getDiscountAmount());
        assertMoney("10.00", sale.getTotalAmount());
    }

    @Test
    void fiftyPercentDiscountIsAccepted() {
        readyEmployee();
        when(productRepository.findById(2L))
                .thenReturn(Optional.of(product("Mouse", "10.00", 10, true)));
        savedSaleIsReturned();
        Sale sale = service.createSale(1L, List.of(line(2L, 1)), new BigDecimal("50"));
        assertMoney("5.00", sale.getDiscountAmount());
        assertMoney("5.00", sale.getTotalAmount());
    }

    @Test
    void discountHalfUpRoundingAtCentBoundary() {
        readyEmployee();
        when(productRepository.findById(2L))
                .thenReturn(Optional.of(product("Small", "0.05", 2, true)));
        savedSaleIsReturned();
        Sale sale = service.createSale(1L, List.of(line(2L, 1)), new BigDecimal("15"));
        assertMoney("0.01", sale.getDiscountAmount());
        assertMoney("0.04", sale.getTotalAmount());
    }

    @Test
    void nullEmployeeIdIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> service.createSale(null, List.of(line(2L, 1)), BigDecimal.ZERO));
        verifyNoInteractions(saleRepository);
    }

    @Test
    void nullProductListIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> service.createSale(1L, null, BigDecimal.ZERO));
    }

    @Test
    void emptyInvoiceIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> service.createSale(1L, List.of(), BigDecimal.ZERO));
    }

    @Test
    void nullDiscountIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> service.createSale(1L, List.of(line(2L, 1)), null));
    }

    @ParameterizedTest
    @ValueSource(strings = {"-0.01", "50.01", "51", "100"})
    void outOfRangeDiscountRejected(String discount) {
        assertThrows(IllegalArgumentException.class,
                () -> service.createSale(1L, List.of(line(2L, 1)), new BigDecimal(discount)));
        verify(saleRepository, never()).save(any());
    }

    @Test
    void employeeNotFoundReturns404TypeException() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class,
                () -> service.createSale(1L, List.of(line(2L, 1)), BigDecimal.ZERO));
    }

    @Test
    void inactiveEmployeeRejected() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee(false)));
        assertThrows(IllegalArgumentException.class,
                () -> service.createSale(1L, List.of(line(2L, 1)), BigDecimal.ZERO));
    }

    @Test
    void nullLineRejected() {
        readyEmployee();
        java.util.List<SaleService.SaleLine> items = new java.util.ArrayList<>();
        items.add(null);
        assertThrows(IllegalArgumentException.class,
                () -> service.createSale(1L, items, BigDecimal.ZERO));
    }

    @Test
    void lineWithoutProductIdRejected() {
        readyEmployee();
        assertThrows(IllegalArgumentException.class,
                () -> service.createSale(1L,
                        List.of(new SaleService.SaleLine(null, 1)), BigDecimal.ZERO));
    }

    @Test
    void lineWithoutQuantityRejected() {
        readyEmployee();
        assertThrows(IllegalArgumentException.class,
                () -> service.createSale(1L, List.of(line(2L, null)), BigDecimal.ZERO));
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0})
    void nonPositiveLineQuantityRejected(int quantity) {
        readyEmployee();
        assertThrows(IllegalArgumentException.class,
                () -> service.createSale(1L, List.of(line(2L, quantity)), BigDecimal.ZERO));
    }

    @Test
    void duplicateProductInOneInvoiceRejectedWithoutSaving() {
        readyEmployee();
        Product p = product("Mouse", "10.00", 10, true);
        when(productRepository.findById(2L)).thenReturn(Optional.of(p));
        assertThrows(IllegalArgumentException.class,
                () -> service.createSale(1L, List.of(line(2L, 1), line(2L, 1)), BigDecimal.ZERO));
        verify(saleRepository, never()).save(any());
    }

    @Test
    void missingProductReturns404TypeException() {
        readyEmployee();
        when(productRepository.findById(2L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class,
                () -> service.createSale(1L, List.of(line(2L, 1)), BigDecimal.ZERO));
    }

    @Test
    void inactiveProductIsRejected() {
        readyEmployee();
        when(productRepository.findById(2L))
                .thenReturn(Optional.of(product("Mouse", "10.00", 10, false)));
        assertThrows(IllegalArgumentException.class,
                () -> service.createSale(1L, List.of(line(2L, 1)), BigDecimal.ZERO));
    }

    @Test
    void insufficientStockRejectedAndQuantityNotChanged() {
        readyEmployee();
        Product p = product("Mouse", "10.00", 10, true);
        when(productRepository.findById(2L)).thenReturn(Optional.of(p));
        assertThrows(IllegalArgumentException.class,
                () -> service.createSale(1L, List.of(line(2L, 11)), BigDecimal.ZERO));
        assertEquals(10, p.getQuantity());
        verify(saleRepository, never()).save(any());
    }

    @Test
    void exactlyAvailableStockCanBeSold() {
        readyEmployee();
        Product p = product("Mouse", "10.00", 10, true);
        when(productRepository.findById(2L)).thenReturn(Optional.of(p));
        savedSaleIsReturned();
        service.createSale(1L, List.of(line(2L, 10)), BigDecimal.ZERO);
        assertEquals(0, p.getQuantity());
    }

    @Test
    void allSalesReturned() {
        Sale sale = new Sale();
        when(saleRepository.findAll()).thenReturn(List.of(sale));
        assertEquals(List.of(sale), service.getAllSales());
    }

    @Test
    void getSaleByIdExisting() {
        Sale sale = new Sale();
        when(saleRepository.findById(1L)).thenReturn(Optional.of(sale));
        assertSame(sale, service.getSaleById(1L));
    }

    @Test
    void getSaleByIdMissingThrows404Type() {
        when(saleRepository.findById(999L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.getSaleById(999L));
    }
}
