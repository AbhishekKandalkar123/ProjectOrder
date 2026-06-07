package com.inventory.service.controller;

import com.inventory.service.beans.entity.Inventory;
import com.inventory.service.repository.InventoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/inventory")
public class InventoryController {

    private final InventoryRepository inventoryRepository;

    @PostMapping
    public Inventory create(@RequestBody Inventory inv) {
        return inventoryRepository.save(inv);
    }

    @GetMapping("/{itemId}")
    public Inventory get(@PathVariable Long itemId) {
        return inventoryRepository.findByItemId(itemId).orElseThrow();
    }
}
