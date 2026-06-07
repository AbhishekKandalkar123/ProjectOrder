package com.inventory.service.service;

public interface InventoryService {

    void reserveStock(Long itemId, int qty);
    public void confirmStock(Long itemId, int qty);
    public void releaseStock(Long itemId, int qty);

}
