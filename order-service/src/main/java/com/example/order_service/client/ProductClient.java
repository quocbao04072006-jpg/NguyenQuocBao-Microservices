package com.example.order_service.client;

import com.example.order_service.dto.ProductResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

@Component
public class ProductClient {
    private final RestClient restClient;

    public ProductClient(RestClient.Builder builder, @Value("${services.product.url}") String baseUrl) {
        this.restClient = builder.baseUrl(baseUrl).build();
    }

    public ProductResponse getById(Long id) {
        try {
            return restClient.get()
                    .uri("/api/products/{id}", id)
                    .retrieve()
                    .onStatus(status -> status.is4xxClientError(), (request, response) -> {
                        throw new IllegalArgumentException("Sản phẩm không tồn tại: " + id);
                    })
                    .onStatus(status -> status.is5xxServerError(), (request, response) -> {
                        throw new IllegalStateException("Product Service đang gặp sự cố");
                    })
                    .body(ProductResponse.class);
        } catch (ResourceAccessException ex) {
            throw new IllegalStateException("Không thể kết nối Product Service", ex);
        }
    }
}
