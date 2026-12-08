package com.example.order_service.dto;

public record OrderResponse(
        Long productId,
        int quantity,
        String status,
        String message
) {
}
