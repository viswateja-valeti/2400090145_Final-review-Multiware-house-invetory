package com.omnistock.inventory.controller;

import com.omnistock.inventory.entity.Warehouse;
import com.omnistock.inventory.service.WarehouseService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/warehouses")
public class WarehouseController {
    private final WarehouseService warehouseService;
    public WarehouseController(WarehouseService warehouseService) { this.warehouseService = warehouseService; }
    @PostMapping public ResponseEntity<Warehouse> createWarehouse(@RequestBody Warehouse warehouse) { return ResponseEntity.ok(warehouseService.createWarehouse(warehouse)); }
    @GetMapping public ResponseEntity<List<Warehouse>> getAllWarehouses() { return ResponseEntity.ok(warehouseService.getAllWarehouses()); }
    @GetMapping("/{id}") public ResponseEntity<Warehouse> getWarehouseById(@PathVariable Long id) { return ResponseEntity.ok(warehouseService.getWarehouseById(id)); }
    @GetMapping("/code/{code}") public ResponseEntity<Warehouse> getWarehouseByCode(@PathVariable String code) { return ResponseEntity.ok(warehouseService.getWarehouseByCode(code)); }
    @PutMapping("/{id}") public ResponseEntity<Warehouse> updateWarehouse(@PathVariable Long id, @RequestBody Warehouse warehouse) { return ResponseEntity.ok(warehouseService.updateWarehouse(id, warehouse)); }
    @DeleteMapping("/{id}") public ResponseEntity<Void> deleteWarehouse(@PathVariable Long id) { warehouseService.deleteWarehouse(id); return ResponseEntity.noContent().build(); }
}
