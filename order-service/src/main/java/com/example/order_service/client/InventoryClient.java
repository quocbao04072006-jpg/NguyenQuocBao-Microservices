package com.example.order_service.client;

import com.example.order_service.dto.InventoryResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

@Component
public class InventoryClient {
    private final RestClient restClient;

    public InventoryClient(RestClient.Builder builder, @Value("${services.inventory.url}") String baseUrl) {
        this.restClient = builder.baseUrl(baseUrl).build();
    }

    public InventoryResponse getByVariantId(Long variantId) {
        try {
            return restClient.get()
                    .uri("/api/inventory/{variantId}", variantId)
                    .retrieve()
                    .onStatus(status -> status.is4xxClientError(),
                            (request, response) -> {
                                throw new IllegalArgumentException("Không tìm thấy tồn kho cho biến thể: " + variantId);
                            })
                    .body(InventoryResponse.class);
        } catch (ResourceAccessException ex) {
            throw new IllegalStateException("Không thể kết nối Inventory Service", ex);
        }
    }
}
