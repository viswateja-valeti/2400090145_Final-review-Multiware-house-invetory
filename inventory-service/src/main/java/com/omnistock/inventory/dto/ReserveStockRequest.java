package com.omnistock.inventory.dto;

public class ReserveStockRequest {

    private Integer quantity;

    public ReserveStockRequest() {
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
}