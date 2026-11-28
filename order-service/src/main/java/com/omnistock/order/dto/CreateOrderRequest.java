package com.omnistock.order.dto;

import java.util.List;

public class CreateOrderRequest {

    private String username;

    private List<OrderItemRequest> items;

    public CreateOrderRequest() {
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public List<OrderItemRequest> getItems() {
        return items;
    }

    public void setItems(List<OrderItemRequest> items) {
        this.items = items;
    }
}