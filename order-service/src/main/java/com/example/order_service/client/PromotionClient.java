package com.example.order_service.client;

import com.example.order_service.dto.VoucherValidationRequest;
import com.example.order_service.dto.VoucherValidationResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

@Component
public class PromotionClient {
    private final RestClient restClient;

    public PromotionClient(RestClient.Builder builder, @Value("${services.promotion.url}") String baseUrl) {
        this.restClient = builder.baseUrl(baseUrl).build();
    }

    public VoucherValidationResponse validate(VoucherValidationRequest request) {
        try {
            return restClient.post()
                    .uri("/api/vouchers/validate")
                    .body(request)
                    .retrieve()
                    .onStatus(status -> status.is4xxClientError(),
                            (httpRequest, response) -> {
                                throw new IllegalArgumentException("Voucher không hợp lệ");
                            })
                    .body(VoucherValidationResponse.class);
        } catch (ResourceAccessException ex) {
            throw new IllegalStateException("Không thể kết nối Promotion Service", ex);
        }
    }
}
