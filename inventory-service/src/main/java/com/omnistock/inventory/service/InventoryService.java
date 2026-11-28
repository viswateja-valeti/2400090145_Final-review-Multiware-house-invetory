package com.omnistock.inventory.service;

import com.omnistock.inventory.entity.Inventory;
import com.omnistock.inventory.repository.InventoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class InventoryService {

    private final InventoryRepository inventoryRepository;

    public InventoryService(InventoryRepository inventoryRepository) {
        this.inventoryRepository = inventoryRepository;
    }

    public Inventory addInventory(Inventory inventory) {

        if (inventory.getQuantity() == null) {
            inventory.setQuantity(0);
        }

        if (inventory.getReservedQuantity() == null) {
            inventory.setReservedQuantity(0);
        }

        if (inventory.getQuantity() < 0) {
            throw new IllegalArgumentException(
                    "Quantity cannot be negative"
            );
        }

        if (inventory.getReservedQuantity() < 0) {
            throw new IllegalArgumentException(
                    "Reserved quantity cannot be negative"
            );
        }

        if (inventory.getReservedQuantity() > inventory.getQuantity()) {
            throw new IllegalArgumentException(
                    "Reserved quantity cannot exceed total quantity"
            );
        }

        if (inventoryRepository
                .findByProductIdAndWarehouseId(
                        inventory.getProductId(),
                        inventory.getWarehouseId())
                .isPresent()) {

            throw new IllegalArgumentException(
                    "Inventory already exists for this product and warehouse"
            );
        }

        return inventoryRepository.save(inventory);
    }

    public List<Inventory> getAllInventory() {
        return inventoryRepository.findAll();
    }

    public Inventory getInventory(
            Long productId,
            Long warehouseId) {

        return inventoryRepository
                .findByProductIdAndWarehouseId(
                        productId,
                        warehouseId)
                .orElseThrow(() ->
                        new RuntimeException("Inventory not found"));
    }

    public List<Inventory> getInventoryByProduct(Long productId) {

        return inventoryRepository.findByProductId(productId);
    }

    public List<Inventory> getInventoryByWarehouse(Long warehouseId) {

        return inventoryRepository.findByWarehouseId(warehouseId);
    }

    public Inventory updateQuantity(
            Long productId,
            Long warehouseId,
            Integer quantity) {

        if (quantity == null || quantity < 0) {
            throw new IllegalArgumentException(
                    "Quantity cannot be negative"
            );
        }

        Inventory inventory = getInventory(productId, warehouseId);

        if (inventory.getReservedQuantity() > quantity) {
            throw new IllegalArgumentException(
                    "Quantity cannot be less than reserved quantity"
            );
        }

        inventory.setQuantity(quantity);

        return inventoryRepository.save(inventory);
    }

    public Integer getAvailableQuantity(
            Long productId,
            Long warehouseId) {

        Inventory inventory =
                getInventory(productId, warehouseId);

        return inventory.getQuantity()
                - inventory.getReservedQuantity();
    }

    // =========================================================
    // RESERVE STOCK
    // =========================================================

    @Transactional
    public Inventory reserveStock(
            Long productId,
            Long warehouseId,
            Integer quantity) {

        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException(
                    "Reservation quantity must be greater than zero"
            );
        }

        Inventory inventory = getInventory(
                productId,
                warehouseId
        );

        int availableQuantity =
                inventory.getQuantity()
                        - inventory.getReservedQuantity();

        if (availableQuantity < quantity) {
            throw new IllegalArgumentException(
                    "Insufficient stock. Available quantity: "
                            + availableQuantity
            );
        }

        inventory.setReservedQuantity(
                inventory.getReservedQuantity() + quantity
        );

        return inventoryRepository.save(inventory);
    }
}