package com.inventory.service.service.Impl;

import com.inventory.service.beans.entity.Inventory;
import com.inventory.service.repository.InventoryRepository;
import com.inventory.service.service.InventoryService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class InventoryServiceImpl implements InventoryService {

    private final InventoryRepository inventoryRepository;

    @Override
    @Transactional
    public void reserveStock(Long itemId, int qty) {
        Inventory inv = inventoryRepository.findByItemIdForUpdate(itemId)
                .orElseThrow(() -> new RuntimeException("Item not found"));

        if (inv.getAvailableQuantity() < qty) {
            throw new RuntimeException("Not enough stock");
        }

        inv.setAvailableQuantity(inv.getAvailableQuantity() - qty);
        inv.setReservedQuantity(inv.getReservedQuantity() + qty);
    }

    @Override
    @Transactional
    public void confirmStock(Long itemId, int qty) {
        Inventory inv = inventoryRepository.findByItemIdForUpdate(itemId).get();

        inv.setReservedQuantity(inv.getReservedQuantity() - qty);
    }

    @Override
    @Transactional
    public void releaseStock(Long itemId, int qty) {
        Inventory inv = inventoryRepository.findByItemIdForUpdate(itemId).get();

        inv.setReservedQuantity(inv.getReservedQuantity() - qty);
        inv.setAvailableQuantity(inv.getAvailableQuantity() + qty);
    }
}
