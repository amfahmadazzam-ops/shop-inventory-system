package com.shop.backend.service;

import com.shop.backend.exception.ResourceNotFoundException;
import com.shop.backend.model.Sale;
import com.shop.backend.model.SaleItem;
import com.shop.backend.repository.SaleItemRepository;
import com.shop.backend.repository.SaleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SaleItemServiceTest {
    @Mock SaleItemRepository itemRepository;
    @Mock SaleRepository saleRepository;
    private SaleItemService service;

    @BeforeEach
    void setUp() { service = new SaleItemService(itemRepository, saleRepository); }

    @Test
    void getSaleItemByIdFound() {
        SaleItem item = new SaleItem();
        when(itemRepository.findById(1L)).thenReturn(Optional.of(item));
        assertSame(item, service.getSaleItemById(1L));
    }

    @Test
    void getSaleItemByIdMissing() {
        when(itemRepository.findById(999L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.getSaleItemById(999L));
    }

    @Test
    void getAllSaleItems() {
        SaleItem item = new SaleItem();
        when(itemRepository.findAll()).thenReturn(List.of(item));
        assertEquals(List.of(item), service.getAllSaleItems());
    }

    @Test
    void getItemsByExistingSaleId() {
        Sale sale = new Sale();
        SaleItem item = new SaleItem();
        sale.addSaleItem(item);
        when(saleRepository.findById(1L)).thenReturn(Optional.of(sale));
        List<SaleItem> results = service.getItemsBySaleId(1L);
        assertEquals(1, results.size());
        assertSame(item, results.get(0));
    }

    @Test
    void emptySaleReturnsEmptyList() {
        when(saleRepository.findById(1L)).thenReturn(Optional.of(new Sale()));
        assertTrue(service.getItemsBySaleId(1L).isEmpty());
    }

    @Test
    void getItemsForMissingSaleThrows404Type() {
        when(saleRepository.findById(999L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.getItemsBySaleId(999L));
    }
}
