
package com.shop.backend.service;

import com.shop.backend.exception.ResourceNotFoundException;
import com.shop.backend.model.Sale;
import com.shop.backend.model.SaleItem;
import com.shop.backend.repository.SaleItemRepository;
import com.shop.backend.repository.SaleRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class SaleItemService {

    private final SaleItemRepository saleItemRepository;
    private final SaleRepository saleRepository;

    public SaleItemService(
            SaleItemRepository saleItemRepository,
            SaleRepository saleRepository) {

        this.saleItemRepository = saleItemRepository;
        this.saleRepository = saleRepository;
    }

    @Transactional(readOnly = true)
    public SaleItem getSaleItemById(Long id) {
        return saleItemRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Sale item not found: " + id
                        ));
    }

    @Transactional(readOnly = true)
    public List<SaleItem> getAllSaleItems() {
        return saleItemRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<SaleItem> getItemsBySaleId(Long saleId) {
        Sale sale = saleRepository.findById(saleId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Sale not found: " + saleId
                        ));

        return new ArrayList<>(sale.getSaleItems());
    }
}
