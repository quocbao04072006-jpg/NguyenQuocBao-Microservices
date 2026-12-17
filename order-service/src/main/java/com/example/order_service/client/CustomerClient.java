package com.example.order_service.client;

import com.example.order_service.dto.CustomerResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

@Component
public class CustomerClient {
    private final RestClient restClient;

    public CustomerClient(RestClient.Builder builder, @Value("${services.customer.url}") String baseUrl) {
        this.restClient = builder.baseUrl(baseUrl).build();
    }

    public CustomerResponse getById(Long id) {
        try {
            return restClient.get()
                    .uri("/api/customers/{id}", id)
                    .retrieve()
                    .onStatus(status -> status.is4xxClientError(),
                            (request, response) -> {
                                throw new IllegalArgumentException("Không tìm thấy khách hàng: " + id);
                            })
                    .body(CustomerResponse.class);
        } catch (ResourceAccessException ex) {
            throw new IllegalStateException("Không thể kết nối Customer Service", ex);
        }
    }
}
