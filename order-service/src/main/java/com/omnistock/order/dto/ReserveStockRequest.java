package com.omnistock.order.dto;

public class ReserveStockRequest {

    private Integer quantity;

    public ReserveStockRequest() {
    }

    public ReserveStockRequest(Integer quantity) {
        this.quantity = quantity;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
}