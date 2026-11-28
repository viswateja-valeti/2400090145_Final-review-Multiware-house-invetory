package com.omnistock.inventory.controller;

import com.omnistock.inventory.dto.ReserveStockRequest;
import com.omnistock.inventory.entity.Inventory;
import com.omnistock.inventory.service.InventoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @PostMapping
    public ResponseEntity<Inventory> addInventory(
            @RequestBody Inventory inventory) {

        return ResponseEntity.ok(
                inventoryService.addInventory(inventory)
        );
    }

    @GetMapping
    public ResponseEntity<List<Inventory>> getAllInventory() {

        return ResponseEntity.ok(
                inventoryService.getAllInventory()
        );
    }

    @GetMapping("/{productId}/{warehouseId}")
    public ResponseEntity<Inventory> getInventory(
            @PathVariable Long productId,
            @PathVariable Long warehouseId) {

        return ResponseEntity.ok(
                inventoryService.getInventory(
                        productId,
                        warehouseId)
        );
    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<List<Inventory>> getInventoryByProduct(
            @PathVariable Long productId) {

        return ResponseEntity.ok(
                inventoryService.getInventoryByProduct(productId)
        );
    }

    @GetMapping("/warehouse/{warehouseId}")
    public ResponseEntity<List<Inventory>> getInventoryByWarehouse(
            @PathVariable Long warehouseId) {

        return ResponseEntity.ok(
                inventoryService.getInventoryByWarehouse(warehouseId)
        );
    }

    @PutMapping("/{productId}/{warehouseId}/quantity")
    public ResponseEntity<Inventory> updateQuantity(
            @PathVariable Long productId,
            @PathVariable Long warehouseId,
            @RequestParam Integer quantity) {

        return ResponseEntity.ok(
                inventoryService.updateQuantity(
                        productId,
                        warehouseId,
                        quantity)
        );
    }

    @GetMapping("/{productId}/{warehouseId}/available")
    public ResponseEntity<Integer> getAvailableQuantity(
            @PathVariable Long productId,
            @PathVariable Long warehouseId) {

        return ResponseEntity.ok(
                inventoryService.getAvailableQuantity(
                        productId,
                        warehouseId)
        );
    }

    // =========================================================
    // RESERVE STOCK
    // =========================================================

    @PostMapping("/{productId}/{warehouseId}/reserve")
    public ResponseEntity<Inventory> reserveStock(
            @PathVariable Long productId,
            @PathVariable Long warehouseId,
            @RequestBody ReserveStockRequest request) {

        return ResponseEntity.ok(
                inventoryService.reserveStock(
                        productId,
                        warehouseId,
                        request.getQuantity()
                )
        );
    }
}