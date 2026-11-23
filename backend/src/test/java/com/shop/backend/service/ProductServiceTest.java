package com.shop.backend.service;

import com.shop.backend.exception.ResourceNotFoundException;
import com.shop.backend.model.Product;
import com.shop.backend.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {
    @Mock ProductRepository repository;
    private ProductService service;

    @BeforeEach
    void setUp() { service = new ProductService(repository); }

    private void returnSavedProduct() {
        when(repository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    private Product existing(int quantity) {
        Product p = new Product();
        p.setName("Mouse");
        p.setPrice(new BigDecimal("15.00"));
        p.setQuantity(quantity);
        p.setActive(true);
        return p;
    }

    @Test
    void addValidProductPersistsActiveRecord() {
        returnSavedProduct();
        Product p = service.addProduct("  Mouse  ", new BigDecimal("15.00"), 20);
        assertAll(() -> assertEquals("Mouse", p.getName()),
                () -> assertEquals(20, p.getQuantity()),
                () -> assertEquals(new BigDecimal("15.00"), p.getPrice()),
                () -> assertTrue(p.getActive()));
        verify(repository).save(p);
    }

    @Test
    void addQuantityZeroIsAccepted() {
        returnSavedProduct();
        assertEquals(0, service.addProduct("Mouse", BigDecimal.ZERO, 0).getQuantity());
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, -5, -100})
    void addNegativeQuantityIsRejected(int qty) {
        assertThrows(IllegalArgumentException.class,
                () -> service.addProduct("Mouse", BigDecimal.ONE, qty));
        verify(repository, never()).save(any());
    }

    @Test
    void addNullQuantityIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> service.addProduct("Mouse", BigDecimal.ONE, null));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   "})
    void addBlankNameIsRejected(String name) {
        assertThrows(IllegalArgumentException.class,
                () -> service.addProduct(name, BigDecimal.ONE, 1));
    }

    @Test
    void nameAt100CharactersAcceptedAnd101Rejected() {
        returnSavedProduct();
        assertEquals(100, service.addProduct("X".repeat(100), BigDecimal.ONE, 1).getName().length());
        assertThrows(IllegalArgumentException.class,
                () -> service.addProduct("X".repeat(101), BigDecimal.ONE, 1));
    }

    @Test
    void nullPriceIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> service.addProduct("Mouse", null, 1));
    }

    @ParameterizedTest
    @ValueSource(strings = {"-0.01", "1.999", "100000000.00"})
    void invalidPricesRejected(String price) {
        assertThrows(IllegalArgumentException.class,
                () -> service.addProduct("Mouse", new BigDecimal(price), 1));
        verify(repository, never()).save(any());
    }

    @ParameterizedTest
    @ValueSource(strings = {"0.00", "0.01", "99999999.99"})
    void priceBoundariesAccepted(String price) {
        returnSavedProduct();
        assertEquals(new BigDecimal(price),
                service.addProduct("Mouse", new BigDecimal(price), 0).getPrice());
    }

    @Test
    void getAllReturnsRepositoryProducts() {
        Product p = existing(5);
        when(repository.findAll()).thenReturn(List.of(p));
        assertEquals(List.of(p), service.getAllProducts());
    }

    @Test
    void findExistingProduct() {
        Product p = existing(5);
        when(repository.findById(1L)).thenReturn(Optional.of(p));
        assertSame(p, service.getProductById(1L));
    }

    @Test
    void missingProductReturnsNotFoundException() {
        when(repository.findById(999L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.getProductById(999L));
    }

    @Test
    void updateProductChangesNameAndPriceWithoutChangingStock() {
        Product p = existing(18);
        when(repository.findById(1L)).thenReturn(Optional.of(p));
        returnSavedProduct();
        Product result = service.updateProduct(1L, " Keyboard ", new BigDecimal("25.00"));
        assertAll(() -> assertEquals("Keyboard", result.getName()),
                () -> assertEquals(new BigDecimal("25.00"), result.getPrice()),
                () -> assertEquals(18, result.getQuantity()));
    }

    @Test
    void invalidUpdateDoesNotSave() {
        assertThrows(IllegalArgumentException.class,
                () -> service.updateProduct(1L, "Keyboard", new BigDecimal("-1")));
        verify(repository, never()).save(any());
    }

    @ParameterizedTest
    @CsvSource({"20,-5,15", "15,-15,0", "15,0,15", "15,5,20"})
    void stockAdjustmentsRespectZeroBoundary(int current, int change, int expected) {
        Product p = existing(current);
        when(repository.findById(1L)).thenReturn(Optional.of(p));
        returnSavedProduct();
        assertEquals(expected, service.updateQuantity(1L, change).getQuantity());
    }

    @Test
    void stockBelowZeroRejectedAndNotSaved() {
        Product p = existing(15);
        when(repository.findById(1L)).thenReturn(Optional.of(p));
        assertThrows(IllegalArgumentException.class, () -> service.updateQuantity(1L, -16));
        assertEquals(15, p.getQuantity());
        verify(repository, never()).save(any());
    }

    @Test
    void nullStockChangeRejected() {
        assertThrows(IllegalArgumentException.class, () -> service.updateQuantity(1L, null));
        verifyNoInteractions(repository);
    }

    @Test
    void integerOverflowIsNotSilentlyAccepted() {
        Product p = existing(Integer.MAX_VALUE);
        when(repository.findById(1L)).thenReturn(Optional.of(p));
        assertThrows(ArithmeticException.class, () -> service.updateQuantity(1L, 1));
        verify(repository, never()).save(any());
    }

    @Test
    void deactivateProduct() {
        Product p = existing(5);
        when(repository.findById(1L)).thenReturn(Optional.of(p));
        returnSavedProduct();
        assertFalse(service.deactivateProduct(1L).getActive());
    }

    @Test
    void activateProduct() {
        Product p = existing(5);
        p.setActive(false);
        when(repository.findById(1L)).thenReturn(Optional.of(p));
        returnSavedProduct();
        assertTrue(service.activateProduct(1L).getActive());
    }
}
