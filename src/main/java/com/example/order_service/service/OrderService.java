package com.example.order_service.service;

import com.example.order_service.client.InventoryClient;
import com.example.order_service.dto.OrderRequest;
import com.example.order_service.dto.OrderResponse;
import org.springframework.stereotype.Service;

@Service
public class OrderService {

    private final InventoryClient inventoryClient;

    public OrderService(InventoryClient inventoryClient) {
        this.inventoryClient = inventoryClient;
    }

    public OrderResponse createOrder(OrderRequest orderRequest) {
        boolean inStock = inventoryClient.isInStocks(orderRequest.productId(), orderRequest.quantity());
        if (inStock) {
            return new OrderResponse(orderRequest.productId(), orderRequest.quantity(), "ACCEPTED", "Order accepted successfully");
        }
        return new OrderResponse(orderRequest.productId(), orderRequest.quantity(), "REJECTED", "Order rejected");
    }
}
