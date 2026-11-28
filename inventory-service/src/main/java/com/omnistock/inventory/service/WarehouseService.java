package com.omnistock.inventory.service;

import com.omnistock.inventory.entity.Warehouse;
import com.omnistock.inventory.repository.WarehouseRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class WarehouseService {
    private final WarehouseRepository warehouseRepository;
    public WarehouseService(WarehouseRepository warehouseRepository) { this.warehouseRepository = warehouseRepository; }
    public Warehouse createWarehouse(Warehouse warehouse) {
        if (warehouseRepository.existsByCode(warehouse.getCode())) throw new IllegalArgumentException("Warehouse with code already exists");
        return warehouseRepository.save(warehouse);
    }
    public List<Warehouse> getAllWarehouses() { return warehouseRepository.findAll(); }
    public Warehouse getWarehouseById(Long id) { return warehouseRepository.findById(id).orElseThrow(() -> new RuntimeException("Warehouse not found")); }
    public Warehouse getWarehouseByCode(String code) { return warehouseRepository.findByCode(code).orElseThrow(() -> new RuntimeException("Warehouse not found")); }
    public Warehouse updateWarehouse(Long id, Warehouse updatedWarehouse) {
        Warehouse warehouse = getWarehouseById(id);
        if (!warehouse.getCode().equals(updatedWarehouse.getCode()) && warehouseRepository.existsByCode(updatedWarehouse.getCode())) throw new IllegalArgumentException("Warehouse with code already exists");
        warehouse.setCode(updatedWarehouse.getCode()); warehouse.setName(updatedWarehouse.getName()); warehouse.setLocation(updatedWarehouse.getLocation()); warehouse.setActive(updatedWarehouse.getActive());
        return warehouseRepository.save(warehouse);
    }
    public void deleteWarehouse(Long id) { warehouseRepository.delete(getWarehouseById(id)); }
}
