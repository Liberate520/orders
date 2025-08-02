package com.example.common.dto;

import lombok.Data;

@Data
public class OrderCreatedEvent {
    private long orderId;
    private long userId;
    private String productId;
    private int quantity;
    private double totalPrice;
}

