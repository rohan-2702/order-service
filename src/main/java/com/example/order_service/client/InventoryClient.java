package com.example.order_service.client;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class InventoryClient {
    private final RestClient inventoryRestClient;

    private InventoryClient(RestClient inventoryRestClient) {
        this.inventoryRestClient = inventoryRestClient;
    }

    public boolean isInStocks(Long productId, int quantity) {
        Boolean response = inventoryRestClient
                .get()
                .uri("/api/inventory/check?productId={productId}&quantity={quantity}", productId, quantity)
                .retrieve()
                .body(Boolean.class);

        if (response == null) {
            throw new IllegalStateException(
                    "Empty response received from Inventory Service"
            );
        }

        return response;
    }
}
